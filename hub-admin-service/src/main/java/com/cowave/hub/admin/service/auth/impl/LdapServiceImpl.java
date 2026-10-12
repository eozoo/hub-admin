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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.auth.biz.SysAuthBiz;
import com.cowave.hub.admin.domain.auth.entity.SysAuthIdentity;
import com.cowave.hub.admin.domain.auth.entity.SysAuthLdap;
import com.cowave.hub.admin.domain.auth.entity.bo.IdentityRegister;
import com.cowave.hub.admin.domain.auth.entity.command.AccountRegister;
import com.cowave.hub.admin.domain.auth.entity.command.LdapBind;
import com.cowave.hub.admin.domain.auth.entity.vo.IdentityBindingVo;
import com.cowave.hub.admin.domain.auth.entity.vo.LdapUserVo;
import com.cowave.hub.admin.domain.auth.entity.vo.LoginVo;
import com.cowave.hub.admin.domain.auth.enums.LoginSource;
import com.cowave.hub.admin.domain.auth.enums.ProviderCode;
import com.cowave.hub.admin.domain.auth.enums.ProviderType;
import com.cowave.hub.admin.domain.auth.remote.LdapRemote;
import com.cowave.hub.admin.domain.auth.repository.facade.SysAuthRepositoryFacade;
import com.cowave.hub.admin.domain.rbac2.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac2.entity.SysUser;
import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysTenantRepositoryFacade;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysUserRepositoryFacade;
import com.cowave.hub.admin.service.auth.LdapService;
import com.cowave.hub.admin.service.auth.support.MfaConfiguration;
import com.cowave.hub.admin.service.auth.support.SysUserDetailsServiceImpl;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.framework.access.operation.OperationInfo;
import com.cowave.hub.admin.domain.sys.biz.SysOperationBiz;
import com.cowave.hub.admin.domain.sys.entity.SysOperation;
import com.cowave.zoo.framework.access.security.AccessUserDetails;
import com.cowave.zoo.framework.access.security.BearerTokenService;
import com.cowave.zoo.framework.helper.redis.RedisHelper;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.cowave.hub.admin.domain.AdminRedisKeys.AUTH_EXTERNAL_REGISTER;
import static com.cowave.hub.admin.domain.auth.enums.AuthType.SYS;
import static com.cowave.hub.admin.domain.rbac2.enums.EnableStatus.ENABLE;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.LOGIN;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM_AUTH;
import static com.cowave.zoo.http.client.constants.HttpCode.*;


/**
 * @author shanhuiming
 */
@RequiredArgsConstructor
@Service
public class LdapServiceImpl implements LdapService {
    private static final long REGISTER_EXPIRATION_MINUTES = 10;
    private final LdapRemote ldapRemote;
    private final BearerTokenService bearerTokenService;
    private final SysOperationBiz operationBiz;
    private final SysAuthBiz authBiz;
    private final SysTenantRepositoryFacade tenantRepositoryFacade;
    private final SysUserRepositoryFacade userRepositoryFacade;
    private final SysAuthRepositoryFacade authRepositoryFacade;
    private final SysUserDetailsServiceImpl userDetailsService;
    private final MfaConfiguration mfaConfiguration;
    private final RedisHelper redisHelper;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public LoginVo authorize(String userAccount, String passWord, String deviceId) {
        SysAuthLdap ldapConfig = authRepositoryFacade.queryLdap();
        HttpAsserts.isTrue(ldapConfig != null && ldapConfig.getLdapStatus() == EnableStatus.ENABLE,
                FORBIDDEN, "{admin.auth.ldap.unavailable}");
        // Ldap认证
        boolean isAuthenticated = ldapRemote.authenticate(ldapConfig, userAccount, passWord);
        HttpAsserts.isTrue(isAuthenticated, UNAUTHORIZED, "{frame.auth.pass.invalid}");
        // Ldap获取用户
        List<SysAuthIdentity> matches = ldapRemote.searchUser(ldapConfig, userAccount);
        HttpAsserts.equals(matches.size(), 1, FORBIDDEN, "{admin.ldap.failed.user}");
        SysAuthIdentity ldapUser = matches.get(0);
        HttpAsserts.isTrue(StringUtils.isNotBlank(ldapUser.getUserAccount())
                && StringUtils.isNotBlank(ldapUser.getExternalSubject())
                && userAccount.equalsIgnoreCase(ldapUser.getUserAccount()), FORBIDDEN, "{admin.ldap.failed.user}");
        // 获取本地Ldap身份信息
        SysAuthIdentity ldapIdentity = authRepositoryFacade.queryLdapIdentity(ldapConfig.getLdapId(), ldapUser.getExternalSubject());
        // 没有绑定过，则返回页面填写注册账号信息
        if (ldapIdentity == null) {
            ldapUser.setLdapId(ldapConfig.getLdapId());
            ldapUser.setIdentityType(ProviderType.LDAP);
            String registerToken = UUID.randomUUID().toString();
            redisHelper.putExpire(AUTH_EXTERNAL_REGISTER.formatted(registerToken),
                    IdentityRegister.from(ldapUser, deviceId), REGISTER_EXPIRATION_MINUTES, TimeUnit.MINUTES);
            return LoginVo.fromRegister(ldapUser, registerToken);
        }
        // Ldap身份禁用
        HttpAsserts.equals(ldapIdentity.getAuthStatus(), ENABLE, FORBIDDEN, "{admin.user.account.disable}", userAccount);
        // 获取本地账号
        SysUser sysUser = userRepositoryFacade.queryById(ldapIdentity.getUserId());
        HttpAsserts.notNull(sysUser, FORBIDDEN, "{admin.user.not.exist}", userAccount);
        // 本地账号禁用
        HttpAsserts.equals(ENABLE, sysUser.getUserStatus(), FORBIDDEN, "{admin.user.account.disable}", userAccount);
        // 更新Ldap身份信息
        ldapUser.setId(ldapIdentity.getId());
        ldapUser.setUserId(sysUser.getUserId());
        ldapUser.setLastSyncTime(Access.accessTime());
        if (StringUtils.isBlank(sysUser.getMfa())) {
            ldapUser.setLastLoginTime(Access.accessTime());
        }
        ldapUser.setUpdateTime(Access.accessTime());
        authBiz.updateIdentity(ldapUser);
        // 签发令牌
        return issueLogin(sysUser, ldapUser, deviceId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public LoginVo registerAccount(AccountRegister register) {
        HttpAsserts.equals(register.getRegisterType(), ProviderType.LDAP,
                UNAUTHORIZED, "{admin.auth.register.type.invalid}");
        // 账号/密码校验，失败允许重试
        int passwdBytes = register.getPassWord().getBytes(StandardCharsets.UTF_8).length;
        HttpAsserts.isTrue(passwdBytes <= 72, BAD_REQUEST, "{admin.auth.register.passwd.invalid}");
        HttpAsserts.isFalse(userRepositoryFacade.accountConflict(register.getUserAccount()),
                BAD_REQUEST, "{admin.user.account.conflict}", register.getUserAccount());
        // Ldap身份信息，获取并清除
        String key = AUTH_EXTERNAL_REGISTER.formatted(register.getRegisterToken());
        IdentityRegister identityRegister = redisHelper.getValueAndDelete(key);
        HttpAsserts.notNull(identityRegister, UNAUTHORIZED, "{admin.auth.register.expired}");
        HttpAsserts.equals(identityRegister.getDeviceId(), register.getDeviceId(),
                UNAUTHORIZED, "{admin.auth.device.invalid}");
        SysAuthIdentity ldapUser = identityRegister.getIdentity();
        // 注册类型
        HttpAsserts.equals(ldapUser.getIdentityType(), ProviderType.LDAP,
                UNAUTHORIZED, "{admin.auth.register.type.invalid}");
        // Ldap配置
        SysAuthLdap ldapConfig = authRepositoryFacade.queryLdap();
        HttpAsserts.isTrue(ldapConfig != null
                        && ldapConfig.getLdapStatus() == EnableStatus.ENABLE
                        && Objects.equals(ldapConfig.getLdapId(), ldapUser.getLdapId()),
                FORBIDDEN, "{admin.auth.register.ldap.unavailable}");
        // 已经被绑定过
        SysAuthIdentity existingIdentity = authRepositoryFacade.queryLdapIdentity(ldapUser.getLdapId(), ldapUser.getExternalSubject());
        HttpAsserts.isNull(existingIdentity, BAD_REQUEST, "{admin.auth.register.already}");
        // 获取公共租户
        SysTenant publicTenant = tenantRepositoryFacade.queryPublicTenant();
        HttpAsserts.notNull(publicTenant, FORBIDDEN, "{admin.tenant.user.invalid}");
        // 创建本地账号
        SysUser sysUser = new SysUser();
        sysUser.setUserAccount(register.getUserAccount());
        sysUser.setUserName(register.getUserName());
        userDetailsService.createAccount(sysUser, register.getPassWord(), false, publicTenant.getTenantId(), Access.accessTime());
        // Ldap注册身份
        ldapUser.setUserId(sysUser.getUserId());
        ldapUser.setAuthStatus(ENABLE);
        ldapUser.setCreateTime(Access.accessTime());
        ldapUser.setUpdateTime(ldapUser.getCreateTime());
        ldapUser.setLastSyncTime(Access.accessTime());
        ldapUser.setLastLoginTime(Access.accessTime());
        authBiz.createIdentity(ldapUser);
        // 签发令牌
        return issueLogin(sysUser, ldapUser, identityRegister.getDeviceId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public IdentityBindingVo bindIdentity(LdapBind ldapBind) {
        // Ldap启用
        SysAuthLdap ldapConfig = authRepositoryFacade.queryLdap();
        HttpAsserts.isTrue(ldapConfig != null && ldapConfig.getLdapStatus() == EnableStatus.ENABLE,
                FORBIDDEN, "{admin.auth.ldap.unavailable}");
        // Ldap登录获取身份信息
        boolean isAuthenticated = ldapRemote.authenticate(ldapConfig, ldapBind.getUserAccount(), ldapBind.getPassWord());
        HttpAsserts.isTrue(isAuthenticated, BAD_REQUEST, "{frame.auth.pass.invalid}");
        List<SysAuthIdentity> matches = ldapRemote.searchUser(ldapConfig, ldapBind.getUserAccount());
        HttpAsserts.equals(matches.size(), 1, BAD_REQUEST, "{admin.ldap.failed.user}");
        SysAuthIdentity identity = matches.get(0);
        HttpAsserts.isTrue(StringUtils.isNotBlank(identity.getExternalSubject())
                        && ldapBind.getUserAccount().equalsIgnoreCase(identity.getUserAccount()),
                BAD_REQUEST, "{admin.ldap.failed.user}");
        // 更新身份信息
        SysAuthIdentity preIdentity = authRepositoryFacade.queryLdapIdentity(ldapConfig.getLdapId(), identity.getExternalSubject());
        identity.setUserId(Access.userId());
        identity.setLdapId(ldapConfig.getLdapId());
        identity.setIdentityType(ProviderType.LDAP);
        identity.setAuthStatus(EnableStatus.ENABLE);
        identity.setLastSyncTime(Access.accessTime());
        identity.setUpdateTime(Access.accessTime());
        if (preIdentity == null) {
            authBiz.createIdentity(identity);
        } else {
            identity.setId(preIdentity.getId());
            identity.setCreateTime(preIdentity.getCreateTime());
            authBiz.updateIdentity(identity);
        }
        return IdentityBindingVo.from(ProviderCode.LDAP, ldapConfig.getLdapStatus(), identity);
    }

    @Override
    public SysAuthLdap getLdap() {
        return authRepositoryFacade.queryLdap();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void editLdap(SysAuthLdap config) {
        SysAuthLdap preLdap = authRepositoryFacade.queryLdap();
        if (preLdap == null) {
            config.setLdapId(null);
            config.setLdapStatus(config.getLdapStatus() == null ? ENABLE : config.getLdapStatus());
            config.setReadonly(config.getReadonly() == null ? 0 : config.getReadonly());
            config.setSubjectProperty(StringUtils.defaultIfBlank(config.getSubjectProperty(), "objectGUID"));
            config.setEnvironment(config.getEnvironment() == null ? Map.of() : config.getEnvironment());
            config.setCreateBy(Access.userAccount());
            config.setCreateTime(Access.accessTime());
        } else {
            config.setLdapId(preLdap.getLdapId());
            config.setLdapStatus(config.getLdapStatus() == null ? preLdap.getLdapStatus() : config.getLdapStatus());
            config.setReadonly(config.getReadonly() == null ? preLdap.getReadonly() : config.getReadonly());
            config.setSubjectProperty(StringUtils.defaultIfBlank(config.getSubjectProperty(), preLdap.getSubjectProperty()));
            config.setEnvironment(config.getEnvironment() == null ? preLdap.getEnvironment() : config.getEnvironment());
            config.setCreateBy(preLdap.getCreateBy());
            config.setCreateTime(preLdap.getCreateTime());
        }
        config.setUpdateBy(Access.userAccount());
        config.setUpdateTime(preLdap == null ? config.getCreateTime() : Access.accessTime());
        authBiz.saveLdap(config);
    }

    @Override
    public void validConfig(SysAuthLdap config) {
        ldapRemote.validConfig(config);
    }

    @Override
    public Page<LdapUserVo> listUser(String ldapAccount) {
        SysAuthLdap config = authRepositoryFacade.queryLdap();
        if (config == null) {
            return Access.page();
        }
        Page<SysAuthIdentity> identities =
                authRepositoryFacade.queryLdapUsers(config.getLdapId(), ldapAccount, Access.page());
        Page<LdapUserVo> result = new Page<>(identities.getCurrent(), identities.getSize(), identities.getTotal());
        result.setRecords(Collections.copyToList(identities.getRecords(), LdapUserVo::from));
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateIdentityStatus(Long identityId, EnableStatus status) {
        SysAuthLdap config = authRepositoryFacade.queryLdap();
        if (config == null) {
            return;
        }
        SysAuthIdentity identity = new SysAuthIdentity();
        identity.setId(identityId);
        identity.setLdapId(config.getLdapId());
        identity.setAuthStatus(status);
        identity.setUpdateTime(Access.accessTime());
        authBiz.updateLdapIdentityStatus(identity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteIdentity(Long identityId) {
        SysAuthLdap config = authRepositoryFacade.queryLdap();
        if (config == null) {
            return;
        }
        authBiz.deleteLdapIdentity(config.getLdapId(), identityId);
    }

    private LoginVo issueLogin(SysUser user, SysAuthIdentity identity, String deviceId) {
        AccessUserDetails userDetails = AccessUserDetails.newUserDetails();
        userDetails.setAccessStore(true);
        userDetails.setAuthType(SYS.getVal());
        userDetails.setUserId(user.getUserId());
        userDetails.setUsername(user.getUserAccount());
        userDetails.setUserNick(user.getUserName());
        userDetails.setLoginSource(LoginSource.LDAP.getVal());
        userDetails.setDeviceId(deviceId);
        // 需要MFA二次认证
        if (StringUtils.isNotBlank(user.getMfa())) {
            userDetails.setAccessStore(false);
            userDetails.setMfaRequired(true);
            userDetails.setAccessToken(mfaConfiguration.buildMfaToken(user.getUserAccount(), identity.getId(), deviceId));
            return LoginVo.from(userDetails);
        }
        // 加载账号权限
        userDetailsService.loadUserAccess(userDetails);
        // 创建令牌
        bearerTokenService.assignAccessRefreshToken(userDetails);
        // 操作日志
        OperationInfo operationInfo = OperationInfo.builder()
                .success(true)
                .opModule(SYSTEM)
                .opType(SYSTEM_AUTH)
                .opAction(LOGIN)
                .desc("LDAP登录：" + identity.getUserAccount())
                .build();
        SysOperation operation = SysOperation.fromOperation(operationInfo);
        operation.setAccess(Access.accessInfo());
        operation.setIp(Access.accessIp());
        operation.setUrl(Access.accessMethod() + " " + Access.accessUrl());
        operation.setOpTime(Access.accessTime());
        operation.setRequest(Access.getAccessLogParams());
        operationBiz.save(operation);
        return LoginVo.from(userDetails);
    }
}
