/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0.txt
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and limitations under the License.
 */
package com.cowave.hub.admin.service.auth.impl;

import com.cowave.hub.admin.domain.sys.enums.OpModule;
import com.cowave.hub.admin.domain.sys.enums.AttachType;
import com.cowave.hub.admin.domain.auth.biz.SysAuthBiz;
import com.cowave.hub.admin.domain.auth.entity.SysAuthIdentity;
import com.cowave.hub.admin.domain.auth.entity.SysAuthLdap;
import com.cowave.hub.admin.domain.auth.entity.SysAuthPasswd;
import com.cowave.hub.admin.domain.auth.entity.SysAuthProvider;
import com.cowave.hub.admin.domain.auth.entity.bo.MfaChallenge;
import com.cowave.hub.admin.domain.auth.entity.command.UserRegister;
import com.cowave.hub.admin.domain.auth.entity.query.OnlineQuery;
import com.cowave.hub.admin.domain.auth.entity.vo.AuthVo;
import com.cowave.hub.admin.domain.auth.entity.vo.LoginVo;
import com.cowave.hub.admin.domain.auth.entity.vo.OnlineAccess;
import com.cowave.hub.admin.domain.auth.entity.vo.OnlineVo;
import com.cowave.hub.admin.domain.auth.enums.LoginSource;
import com.cowave.hub.admin.domain.auth.enums.ProviderType;
import com.cowave.hub.admin.domain.auth.repository.facade.SysAuthRepositoryFacade;
import com.cowave.hub.admin.domain.rbac2.entity.SysMenu;
import com.cowave.hub.admin.domain.rbac2.entity.vo.Route;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysMenuRepositoryFacade;
import com.cowave.hub.admin.domain.rbac2.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac2.entity.SysUser;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysTenantRepositoryFacade;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysUserRepositoryFacade;
import com.cowave.hub.admin.domain.sys.biz.SysAttachBiz;
import com.cowave.hub.admin.domain.sys.repository.facade.SysConfigRepositoryFacade;
import com.cowave.hub.admin.service.auth.AuthService;
import com.cowave.hub.admin.service.auth.support.MfaConfiguration;
import com.cowave.hub.admin.service.auth.support.SysUserDetailsServiceImpl;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.framework.access.operation.OperationInfo;
import com.cowave.hub.admin.domain.sys.biz.SysOperationBiz;
import com.cowave.hub.admin.domain.sys.entity.SysOperation;
import com.cowave.zoo.framework.access.security.*;
import com.cowave.zoo.framework.helper.redis.RedisHelper;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.http.client.asserts.HttpHintException;
import com.cowave.zoo.http.client.response.Response;
import io.jsonwebtoken.Claims;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static com.cowave.hub.admin.domain.AdminRedisKeys.*;
import static com.cowave.hub.admin.domain.rbac2.enums.EnableStatus.ENABLE;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.LOGIN;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.*;
import static com.cowave.zoo.framework.access.security.BearerTokenDelegate.CLAIM_USER_ACCOUNT;
import static com.cowave.zoo.framework.access.security.Permission.ROLE_ADMIN;
import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;
import static com.cowave.zoo.http.client.constants.HttpCode.FORBIDDEN;
import static com.cowave.zoo.http.client.constants.HttpCode.UNAUTHORIZED;

/**
 * @author shanhuiming
 */
@RequiredArgsConstructor
@Service
public class AuthServiceImpl implements AuthService {
    private final BearerTokenService bearerTokenService;
    private final AuthenticationManager authenticationManager;
    private final RedisHelper redisHelper;
    private final MfaConfiguration mfaConfiguration;
    private final SysOperationBiz operationBiz;
    private final SysAuthBiz authBiz;
    private final SysAttachBiz attachBiz;
    private final SysMenuRepositoryFacade menuRepositoryFacade;
    private final SysConfigRepositoryFacade configRepositoryFacade;
    private final SysAuthRepositoryFacade authRepositoryFacade;
    private final SysUserRepositoryFacade userRepositoryFacade;
    private final SysTenantRepositoryFacade tenantAccessRepositoryFacade;
    private final SysUserDetailsServiceImpl userDetailsService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public String register(UserRegister userRegister) {
        // 注册开关
        boolean registerOnOff = configRepositoryFacade.queryConfigValue(null, "hub.registerOnOff");
        HttpAsserts.isTrue(registerOnOff, FORBIDDEN, "{admin.register.disable}");
        // 默认租户
        SysTenant publicTenant = tenantAccessRepositoryFacade.queryPublicTenant();
        HttpAsserts.notNull(publicTenant, BAD_REQUEST, "{admin.tenant.user.invalid}");
        // 账号冲突
        String userAccount = userRegister.getUserAccount();
        HttpAsserts.isFalse(userRepositoryFacade.accountConflict(userAccount),
                BAD_REQUEST, "{admin.user.account.conflict}", userAccount);
        // 默认密码
        String initPasswd = configRepositoryFacade.queryConfigValue(null, "hub.initPassword");
        HttpAsserts.notNull(initPasswd, BAD_REQUEST, "{admin.user.passwd.null}");
        int passwdBytes = initPasswd.getBytes(StandardCharsets.UTF_8).length;
        HttpAsserts.isTrue(passwdBytes <= 72, BAD_REQUEST, "{admin.user.passwd.length}");
        // 用户信息
        SysUser user = new SysUser();
        user.setUserAccount(userAccount);
        user.setUserName(userRegister.getUserName());
        user.setUserEmail(userRegister.getUserEmail());
        userDetailsService.createAccount(user, initPasswd, true, publicTenant.getTenantId(), Access.accessTime());
        return initPasswd;
    }

    @Override
    public LoginVo login(String userAccount, String passwd, String deviceId) {
        Long lockTime = redisHelper.getExpire(AUTH_LOCK.formatted(userAccount));
        if (lockTime != null && lockTime > 0) {
            long minutes = (lockTime + 59) / 60;
            throw new HttpHintException(BAD_REQUEST, "{admin.auth.locked}", minutes);
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new TenantUsernamePasswordAuthenticationToken(null, userAccount, passwd));
            AccessUserDetails userDetails = (AccessUserDetails) authentication.getPrincipal();
            userDetails.setDeviceId(deviceId);
            // 如果有MFA，需要二次认证
            if (!userDetails.isMfaRequired()) {
                completeLogin(userDetails, "用户登录：" + userAccount, null);
            } else {
                userDetails.setAccessToken(mfaConfiguration.buildMfaToken(userAccount, null, deviceId));
            }
            return LoginVo.from(userDetails);
        } catch (BadCredentialsException e) {
            // 5min内最多允许尝试5次密码，否则锁定30min
            Long failCount = redisHelper.incrementValue(AUTH_FAILS.formatted(userAccount), 1);
            if (failCount == 1) {
                redisHelper.expire(AUTH_FAILS.formatted(userAccount), 300, TimeUnit.SECONDS);
            }
            if (failCount >= 5) {
                redisHelper.putExpire(AUTH_LOCK.formatted(userAccount), "-", 1800, TimeUnit.SECONDS);
                throw new HttpHintException(BAD_REQUEST, "{admin.auth.locked}", 30);
            }
            throw new HttpHintException(BAD_REQUEST, "{admin.auth.failed}", 5 - failCount);
        }
    }

    @Override
    public LoginVo mfa(String mfaToken, String mfaCode, String deviceId) {
        // 解析校验MFA令牌
        Claims claims = mfaConfiguration.parseMfaToken(mfaToken);
        String mfaId = claims.getId();
        String userAccount = claims.get(CLAIM_USER_ACCOUNT, String.class);
        MfaChallenge challenge = redisHelper.getValueAndDelete(AUTH_MFA.formatted(mfaId));
        HttpAsserts.notNull(challenge, UNAUTHORIZED, "{frame.auth.access.invalid}");
        HttpAsserts.equals(challenge.getUserAccount(), userAccount, UNAUTHORIZED, "{frame.auth.access.invalid}");
        HttpAsserts.equals(challenge.getDeviceId(), deviceId, UNAUTHORIZED, "{frame.auth.access.invalid}");
        // 加载用户身份信息
        AccessUserDetails userDetails = userDetailsService.loadMfaUser(userAccount, mfaCode);
        userDetails.setDeviceId(deviceId);
        SysAuthIdentity identity = null;
        String loginDescription = "用户登录：" + userAccount;
        if (challenge.getIdentityId() != null) {
            identity = authRepositoryFacade.queryIdentityById(challenge.getIdentityId());
            HttpAsserts.isTrue(identity != null && Objects.equals(identity.getUserId(), userDetails.getUserId())
                    && identity.getAuthStatus() == ENABLE, FORBIDDEN, "{admin.auth.provider.unavailable}");
            if (identity.getIdentityType() == ProviderType.LDAP) {
                SysAuthLdap ldap = authRepositoryFacade.queryLdap();
                HttpAsserts.isTrue(ldap != null
                                && ldap.getLdapStatus() == ENABLE
                                && Objects.equals(ldap.getLdapId(), identity.getLdapId()),
                        FORBIDDEN, "{admin.auth.ldap.unavailable}");
                loginDescription = "LDAP登录：" + identity.getUserAccount();
                userDetails.setLoginSource(LoginSource.LDAP.getVal());
            } else {
                SysAuthProvider provider = authRepositoryFacade.queryOauthProviderById(identity.getProviderId());
                HttpAsserts.isTrue(provider != null && provider.getStatus() == ENABLE,
                        FORBIDDEN, "{admin.auth.provider.unavailable}");
                loginDescription = provider.getProviderCode().getVal() + "登录：" + identity.getUserAccount();
                userDetails.setLoginSource(provider.getProviderCode().getVal());
            }
        }
        // 加载权限，构造令牌
        completeLogin(userDetails, loginDescription, identity);
        return LoginVo.from(userDetails);
    }

    @Override
    public LoginVo refresh(String refreshToken) throws Exception{
        return LoginVo.from(bearerTokenService.refreshAccessRefreshToken(refreshToken));
    }

    @Override
    public void logout() throws IOException {
        bearerTokenService.revoke();
    }

    @Override
    public AuthVo getAuth() throws Exception {
        AccessUserDetails userDetails = Access.userDetails();
        Integer userId = userDetails.getUserId();
        Integer tenantId = userDetails.getTenantId();
        // 用户信息
        AuthVo authVo = new AuthVo();
        authVo.setUserId(userId);
        authVo.setUserName(userDetails.getUserNick());
        authVo.setRoles(userDetails.getRoles());
        authVo.setPermissions(userDetails.getPermissions());
        authVo.setTenantId(tenantId);
        authVo.setTenantCode(userDetails.getTenantCode());
        // 修改密码提示
        SysAuthPasswd authPasswd = authRepositoryFacade.queryCurrentPasswd(userId, Access.accessTime());
        authVo.setNeedChangePasswd(authPasswd == null ? 0 : authPasswd.getNeedChange());
        // 菜单权限
        SysTenant tenant = tenantAccessRepositoryFacade.queryById(tenantId);
        authVo.setTenantTitle(tenant == null ? null : tenant.getTitle());
        authVo.setTenantLogo(tenant == null ? null : tenant.getTenantLogo());
        List<SysMenu> menus = userDetails.getRoles().contains(ROLE_ADMIN)
                ? menuRepositoryFacade.queryMenusByAdmin(tenantId)
                : menuRepositoryFacade.queryMenusByUser(tenantId, userId);
        authVo.setMenus(Route.fromMenus(menus));
        // 用户头像
        String avatarUrl = attachBiz.previewLatestByOwner(Access.userAccount(), OpModule.SYSTEM_USER, AttachType.AVATAR);
        if (avatarUrl != null) {
            authVo.setAvatar(avatarUrl);
        } else {
            SysUser user = userRepositoryFacade.queryById(userId);
            authVo.setAvatar(user == null ? null : user.getUserAvatar());
        }
        return authVo;
    }

    @Override
    public Response.Page<OnlineVo> onlineList(OnlineQuery query) {
        // 检索令牌索引
        List<OnlineIndex> indexes = bearerTokenService.listTenantOnlineIndex(
                Access.tenantCode(), query.getBeginTime(), query.getEndTime());
        if (StringUtils.isNotBlank(query.getUserAccount())) {
            indexes = Collections.filterToList(indexes, index -> StringUtils.containsIgnoreCase(
                    index.getUserAccount(), query.getUserAccount().trim()));
        }
        // 令牌信息
        List<OnlineVo> onlineList = new ArrayList<>();
        for (OnlineToken onlineToken : bearerTokenService.listOnlineToken(indexes)) {
            // Refresh令牌
            RefreshTokenInfo refresh = onlineToken.getRefreshToken();
            // 授权列表
            List<OnlineAccess> grants = new ArrayList<>();
            // Access授权
            for (AccessTokenInfo accessToken : onlineToken.getAccessTokens()) {
                if (Objects.equals(refresh.getTenantCode(), accessToken.getTenantCode())) {
                    grants.add(new OnlineAccess(accessToken));
                }
            }
            // OAuth授权
            for (RefreshTokenInfo oauthToken : onlineToken.getOauthTokens()) {
                if (Objects.equals(refresh.getTenantCode(), oauthToken.getTenantCode())) {
                    grants.add(new OnlineAccess(oauthToken));
                }
            }
            onlineList.add(OnlineVo.builder()
                    .deviceId(refresh.getDeviceId())
                    .tenantCode(refresh.getTenantCode())
                    .refreshId(refresh.getRefreshId())
                    .authType(refresh.getAuthType())
                    .loginSource(LoginSource.of(refresh.getLoginSource()))
                    .userAccount(refresh.getUserAccount())
                    .userName(refresh.getUserName())
                    .cluster(refresh.getClusterName())
                    .loginIp(refresh.getLoginIp())
                    .loginTime(refresh.getLoginTime())
                    .accessList(grants)
                    .build());
        }
        int total = onlineList.size();
        int pageSize = Math.max(1, Access.pageSize());
        long offset = (long) (Math.max(1, Access.pageIndex()) - 1) * pageSize;
        int from = (int) Math.min(offset, total);
        int to = Math.min(from + pageSize, total);
        return new Response.Page<>(onlineList.subList(from, to), total);
    }

    @Override
    public void revokeAccess(String userAccount, String deviceId, String accessId) {
        requireCurrentTenantDevice(userAccount, deviceId);
        bearerTokenService.revokeAccessToken(userAccount, deviceId, Access.tenantCode(), accessId);
    }

    @Override
    public void revokeRefresh(String userAccount, String deviceId) {
        requireCurrentTenantDevice(userAccount, deviceId);
        bearerTokenService.revokeRefreshToken(userAccount, deviceId);
    }

    private void completeLogin(AccessUserDetails userDetails, String loginDescription, SysAuthIdentity identity) {
        // 租户权限信息
        userDetailsService.loadUserAccess(userDetails);
        // 生成令牌
        bearerTokenService.assignAccessRefreshToken(userDetails);
        redisHelper.delete(AUTH_FAILS.formatted(userDetails.getUsername()), AUTH_LOCK.formatted(userDetails.getUsername()));
        if (identity != null) {
            identity.setLastLoginTime(new Date());
            authBiz.updateIdentity(identity);
        }
        // 操作日志
        OperationInfo operationInfo = OperationInfo.builder()
                .success(true)
                .opModule(SYSTEM)
                .opType(SYSTEM_AUTH)
                .opAction(LOGIN)
                .desc(loginDescription)
                .build();
        SysOperation operation = SysOperation.fromOperation(operationInfo);
        operation.setAccess(Access.accessInfo());
        operation.setIp(Access.accessIp());
        operation.setUrl(Access.accessMethod() + " " + Access.accessUrl());
        operation.setOpTime(Access.accessTime());
        operation.setRequest(Access.getAccessLogParams());
        operationBiz.save(operation);
    }

    private void requireCurrentTenantDevice(String userAccount, String deviceId) {
        boolean found = bearerTokenService.listTenantOnlineIndex(Access.tenantCode(), null, null)
                .stream().anyMatch(index -> Objects.equals(index.getUserAccount(), userAccount)
                                && Objects.equals(index.getDeviceId(), deviceId));
        HttpAsserts.isTrue(found, FORBIDDEN, "{frame.auth.access.denied}");
    }
}
