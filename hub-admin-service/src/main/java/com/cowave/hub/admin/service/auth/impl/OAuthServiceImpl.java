/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0.txt
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and limitations under the License.
 */
package com.cowave.hub.admin.service.auth.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.auth.biz.SysAuthBiz;
import com.cowave.hub.admin.domain.auth.entity.SysAuthIdentity;
import com.cowave.hub.admin.domain.auth.entity.SysAuthProvider;
import com.cowave.hub.admin.domain.auth.entity.bo.BilibiliUser;
import com.cowave.hub.admin.domain.auth.entity.bo.IdentityRegister;
import com.cowave.hub.admin.domain.auth.entity.bo.GithubUser;
import com.cowave.hub.admin.domain.auth.entity.bo.GitlabUser;
import com.cowave.hub.admin.domain.auth.entity.bo.IdentityBindState;
import com.cowave.hub.admin.domain.auth.entity.bo.QqUser;
import com.cowave.hub.admin.domain.auth.entity.bo.DingtalkUser;
import com.cowave.hub.admin.domain.auth.entity.bo.WechatUser;
import com.cowave.hub.admin.domain.auth.entity.command.AccountRegister;
import com.cowave.hub.admin.domain.auth.entity.command.OAuthConfigUpdate;
import com.cowave.hub.admin.domain.auth.entity.query.OAuthUserQuery;
import com.cowave.hub.admin.domain.auth.entity.vo.IdentityBindingVo;
import com.cowave.hub.admin.domain.auth.entity.vo.LoginVo;
import com.cowave.hub.admin.domain.auth.entity.vo.OAuthUserVo;
import com.cowave.hub.admin.domain.auth.enums.ProviderCode;
import com.cowave.hub.admin.domain.auth.enums.ProviderType;
import com.cowave.hub.admin.domain.auth.remote.BilibiliRemote;
import com.cowave.hub.admin.domain.auth.remote.GithubRemote;
import com.cowave.hub.admin.domain.auth.remote.GitlabRemote;
import com.cowave.hub.admin.domain.auth.remote.QqRemote;
import com.cowave.hub.admin.domain.auth.remote.DingtalkRemote;
import com.cowave.hub.admin.domain.auth.remote.WechatRemote;
import com.cowave.hub.admin.domain.auth.repository.facade.SysAuthRepositoryFacade;
import com.cowave.hub.admin.domain.rbac2.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac2.entity.SysUser;
import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysTenantRepositoryFacade;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysUserRepositoryFacade;
import com.cowave.hub.admin.service.auth.OAuthService;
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
import com.cowave.zoo.http.client.asserts.HttpException;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.cowave.hub.admin.domain.AdminRedisKeys.AUTH_EXTERNAL_REGISTER;
import static com.cowave.hub.admin.domain.AdminRedisKeys.AUTH_OAUTH_BIND_STATE;
import static com.cowave.hub.admin.domain.AdminRedisKeys.AUTH_OAUTH_STATE;
import static com.cowave.hub.admin.domain.auth.enums.AuthType.SYS;
import static com.cowave.hub.admin.domain.rbac2.enums.EnableStatus.ENABLE;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.LOGIN;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM_AUTH;
import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;
import static com.cowave.zoo.http.client.constants.HttpCode.FORBIDDEN;
import static com.cowave.zoo.http.client.constants.HttpCode.UNAUTHORIZED;

/**
 * @author shanhuiming
 */
@RequiredArgsConstructor
@Service
public class OAuthServiceImpl implements OAuthService {
    private static final long REGISTER_EXPIRATION_MINUTES = 10;
    private final RedisHelper redisHelper;
    private final MfaConfiguration mfaConfiguration;
    private final SysOperationBiz operationBiz;
    private final SysAuthBiz authBiz;
    private final QqRemote qqRemote;
    private final GitlabRemote gitlabRemote;
    private final GithubRemote githubRemote;
    private final DingtalkRemote dingtalkRemote;
    private final WechatRemote wechatRemote;
    private final BilibiliRemote bilibiliRemote;
    private final SysAuthRepositoryFacade authRepositoryFacade;
    private final SysUserRepositoryFacade userRepositoryFacade;
    private final SysTenantRepositoryFacade tenantRepositoryFacade;
    private final SysUserDetailsServiceImpl userDetailsService;
    private final BearerTokenService bearerTokenService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public LoginVo authorize(ProviderCode providerCode, String code, String state, String deviceId) {
        SysAuthProvider provider = authRepositoryFacade.queryOauthProviderByCode(providerCode);
        HttpAsserts.isTrue(provider != null && provider.getStatus() == ENABLE,
                FORBIDDEN, "{admin.auth.provider.unavailable}");
        // state只使用一次，校验providerId与providerCode一致性
        Integer providerId = redisHelper.getValueAndDelete(AUTH_OAUTH_STATE.formatted(state));
        HttpAsserts.equals(provider.getProviderId(), providerId,
                UNAUTHORIZED, "{admin.auth.provider.state.invalid}");
        // 获取provider用户
        SysAuthIdentity identity = queryIdentity(provider, providerCode, code);
        // 获取provider用户的本地身份
        SysAuthIdentity preIdentity = authRepositoryFacade.queryProviderIdentity(provider.getProviderId(), identity.getExternalSubject());
        if (preIdentity == null) {
            // 暂存provider用户信息，完成本地账号注册后再签发登录令牌
            String registerToken = UUID.randomUUID().toString();
            redisHelper.putExpire(AUTH_EXTERNAL_REGISTER.formatted(registerToken),
                    IdentityRegister.from(identity, deviceId), REGISTER_EXPIRATION_MINUTES, TimeUnit.MINUTES);
            return LoginVo.fromRegister(identity, registerToken);
        }
        // 如果身份和账号没有禁用，则更新下身份信息，并签发令牌
        HttpAsserts.equals(preIdentity.getAuthStatus(), ENABLE,
                FORBIDDEN, "{admin.user.account.disable}", identity.getUserAccount());
        SysUser user = userRepositoryFacade.queryById(preIdentity.getUserId());
        HttpAsserts.notNull(user, FORBIDDEN, "{admin.user.not.exist}", identity.getUserAccount());
        HttpAsserts.equals(ENABLE, user.getUserStatus(), FORBIDDEN, "{admin.user.account.disable}", user.getUserAccount());
        preIdentity.setUserAccount(identity.getUserAccount());
        preIdentity.setUserName(identity.getUserName());
        preIdentity.setUserEmail(identity.getUserEmail());
        preIdentity.setUserAvatar(identity.getUserAvatar());
        preIdentity.setCorpId(identity.getCorpId());
        preIdentity.setMemberId(identity.getMemberId());
        preIdentity.setLastSyncTime(Access.accessTime());
        if (StringUtils.isBlank(user.getMfa())) {
            preIdentity.setLastLoginTime(Access.accessTime());
        }
        preIdentity.setUpdateTime(Access.accessTime());
        authBiz.updateIdentity(preIdentity);
        return issueLogin(user, preIdentity, providerCode, deviceId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public LoginVo registerAccount(AccountRegister register) {
        HttpAsserts.equals(register.getRegisterType(), ProviderType.OAUTH,
                UNAUTHORIZED, "{admin.auth.register.type.invalid}");
        // 账号/密码校验，失败允许重试
        int passwdBytes = register.getPassWord().getBytes(StandardCharsets.UTF_8).length;
        HttpAsserts.isTrue(passwdBytes <= 72, BAD_REQUEST, "{admin.auth.register.passwd.invalid}");
        HttpAsserts.isFalse(userRepositoryFacade.accountConflict(register.getUserAccount()),
                BAD_REQUEST, "{admin.user.account.conflict}", register.getUserAccount());
        // provider用户信息，只使用一次
        String key = AUTH_EXTERNAL_REGISTER.formatted(register.getRegisterToken());
        IdentityRegister registerContext = redisHelper.getValueAndDelete(key);
        HttpAsserts.notNull(registerContext, UNAUTHORIZED, "{admin.auth.register.expired}");
        HttpAsserts.equals(registerContext.getDeviceId(), register.getDeviceId(),
                UNAUTHORIZED, "{admin.auth.device.invalid}");
        SysAuthIdentity identity = registerContext.getIdentity();
        HttpAsserts.equals(identity.getIdentityType(), ProviderType.OAUTH,
                UNAUTHORIZED, "{admin.auth.register.type.invalid}");
        // 检查Provider配置，防止有变化
        SysAuthProvider provider = authRepositoryFacade.queryOauthProviderById(identity.getProviderId());
        HttpAsserts.isTrue(provider != null && provider.getStatus() == ENABLE,
                FORBIDDEN, "{admin.auth.provider.unavailable}");
        // 已经绑定过，则拒绝
        SysAuthIdentity existingIdentity =
                authRepositoryFacade.queryProviderIdentity(identity.getProviderId(), identity.getExternalSubject());
        HttpAsserts.isNull(existingIdentity, BAD_REQUEST, "{admin.auth.register.already}");
        // 创建本地账号，保存身份信息，并签发令牌
        SysTenant publicTenant = tenantRepositoryFacade.queryPublicTenant();
        HttpAsserts.notNull(publicTenant, FORBIDDEN, "{admin.tenant.user.invalid}");
        SysUser user = new SysUser();
        user.setUserAccount(register.getUserAccount());
        user.setUserName(register.getUserName());
        user.setUserAvatar(identity.getUserAvatar());
        userDetailsService.createAccount(user, register.getPassWord(), false, publicTenant.getTenantId(), Access.accessTime());
        identity.setUserId(user.getUserId());
        identity.setAuthStatus(ENABLE);
        identity.setCreateTime(Access.accessTime());
        identity.setUpdateTime(identity.getCreateTime());
        identity.setLastSyncTime(Access.accessTime());
        identity.setLastLoginTime(Access.accessTime());
        authBiz.createIdentity(identity);
        return issueLogin(user, identity, provider.getProviderCode(), registerContext.getDeviceId());
    }

    @Override
    public String bindIdentity(ProviderCode providerCode) {
        // provider配置检查
        SysAuthProvider provider = authRepositoryFacade.queryOauthProviderByCode(providerCode);
        HttpAsserts.isTrue(provider != null && provider.getStatus() == ENABLE,
                FORBIDDEN, "{admin.auth.provider.unavailable}");
        HttpAsserts.isTrue(StringUtils.isNoneBlank(provider.getAuthUrl(), provider.getClientId(),
                        provider.getRedirectUrl(), provider.getResponseType()),
                FORBIDDEN, "{admin.auth.provider.config.invalid}");
        // 授权url
        String state = UUID.randomUUID().toString();
        String authorizeUrl = provider.buildAuthorizeUrl(state);
        // 暂存绑定凭证，然后返回provider授权url
        IdentityBindState bindState = new IdentityBindState();
        bindState.setUserId(Access.userId());
        bindState.setProviderId(provider.getProviderId());
        redisHelper.putExpire(AUTH_OAUTH_BIND_STATE.formatted(state), bindState, REGISTER_EXPIRATION_MINUTES, TimeUnit.MINUTES);
        return authorizeUrl;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public IdentityBindingVo bindCallback(ProviderCode providerCode, String code, String state) {
        SysAuthProvider provider = authRepositoryFacade.queryOauthProviderByCode(providerCode);
        HttpAsserts.isTrue(provider != null && provider.getStatus() == ENABLE,
                FORBIDDEN, "{admin.auth.provider.unavailable}");
        // 获取绑定凭证，只使用一次
        IdentityBindState bindState = redisHelper.getValueAndDelete(AUTH_OAUTH_BIND_STATE.formatted(state));
        HttpAsserts.notNull(bindState, BAD_REQUEST, "{admin.auth.provider.state.invalid}");
        HttpAsserts.isTrue(Objects.equals(Access.userId(), bindState.getUserId())
                        && Objects.equals(provider.getProviderId(), bindState.getProviderId()),
                BAD_REQUEST, "{admin.auth.provider.state.invalid}");

        // 获取provider用户
        SysAuthIdentity identity = queryIdentity(provider, providerCode, code);
        // 获取provider用户的本地身份
        SysAuthIdentity preIdentity = authRepositoryFacade.queryProviderIdentity(provider.getProviderId(), identity.getExternalSubject());
        // 创建或更新本地身份绑定信息
        identity.setUserId(Access.userId());
        identity.setAuthStatus(ENABLE);
        identity.setLastSyncTime(Access.accessTime());
        identity.setUpdateTime(Access.accessTime());
        if (preIdentity == null) {
            authBiz.createIdentity(identity);
        } else {
            identity.setId(preIdentity.getId());
            identity.setCreateTime(preIdentity.getCreateTime());
            authBiz.updateIdentity(identity);
        }
        return IdentityBindingVo.from(providerCode, provider.getStatus(), identity);
    }

    @Override
    public SysAuthProvider getOauth(ProviderCode providerCode) {
        return authRepositoryFacade.queryOauthProviderByCode(providerCode);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void editOauth(ProviderCode providerCode, OAuthConfigUpdate oauthConfig) {
        SysAuthProvider provider = authRepositoryFacade.queryOauthProviderByCode(providerCode);
        if (provider == null) {
            provider = new SysAuthProvider();
            provider.setProviderCode(providerCode);
            provider.setProviderType(ProviderType.OAUTH);
            provider.setProviderName(providerCode.getVal());
            provider.setGrantType("authorization_code");
            provider.setResponseType("code");
            provider.setCreateBy(Access.userAccount());
            provider.setCreateTime(Access.accessTime());
        }
        provider.setClientId(oauthConfig.getClientId());
        provider.setClientSecret(oauthConfig.getClientSecret());
        provider.setAuthUrl(oauthConfig.getAuthUrl());
        provider.setRedirectUrl(oauthConfig.getRedirectUrl());
        provider.setAuthScope(oauthConfig.getAuthScope());
        provider.setCorpId(oauthConfig.getCorpId());
        provider.setAgentId(oauthConfig.getAgentId());
        provider.setStatus(oauthConfig.getStatus());
        provider.setUpdateBy(Access.userAccount());
        provider.setUpdateTime(Access.accessTime());
        authBiz.saveOauthProvider(provider);
    }

    @Override
    public Page<OAuthUserVo> listUser(ProviderCode providerCode, OAuthUserQuery userQuery) {
        SysAuthProvider provider = authRepositoryFacade.queryOauthProviderByCode(providerCode);
        if (provider == null) {
            return Access.page();
        }

        Page<SysAuthIdentity> identities = authRepositoryFacade.queryProviderUsers(
                provider.getProviderId(), userQuery.getUserAccount(), Access.page());
        Page<OAuthUserVo> result = new Page<>(identities.getCurrent(), identities.getSize(), identities.getTotal());
        result.setRecords(Collections.copyToList(identities.getRecords(), OAuthUserVo::from));
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateIdentityStatus(ProviderCode providerCode, Long identityId, EnableStatus status) {
        SysAuthProvider provider = authRepositoryFacade.queryOauthProviderByCode(providerCode);
        if (provider != null) {
            SysAuthIdentity identity = new SysAuthIdentity();
            identity.setId(identityId);
            identity.setProviderId(provider.getProviderId());
            identity.setAuthStatus(status);
            identity.setUpdateTime(Access.accessTime());
            authBiz.updateProviderIdentityStatus(identity);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteIdentity(ProviderCode providerCode, Long identityId) {
        SysAuthProvider provider = authRepositoryFacade.queryOauthProviderByCode(providerCode);
        if (provider != null) {
            authBiz.deleteProviderIdentity(provider.getProviderId(), identityId);
        }
    }

    private SysAuthIdentity queryIdentity(SysAuthProvider provider, ProviderCode providerCode, String code) {
        SysAuthIdentity identity = new SysAuthIdentity();
        identity.setProviderId(provider.getProviderId());
        identity.setIdentityType(ProviderType.OAUTH);
        switch (providerCode) {
            case GITLAB: {
                GitlabUser user = gitlabRemote.getUser(provider, code);
                HttpAsserts.isTrue(user != null && user.getId() != null && StringUtils.isNotBlank(user.getUsername()),
                        FORBIDDEN, "{admin.auth.gitlab.user.invalid}");
                identity.setExternalSubject(user.getId().toString());
                identity.setUserAccount(user.getUsername());
                identity.setUserName(user.getName());
                identity.setUserEmail(user.getEmail());
                identity.setUserAvatar(user.getAvatarUrl());
                break;
            }
            case GITHUB: {
                GithubUser user = githubRemote.getUser(provider, code);
                HttpAsserts.isTrue(user != null && user.getId() != null && StringUtils.isNotBlank(user.getLogin()),
                        FORBIDDEN, "{admin.auth.github.user.invalid}");
                identity.setExternalSubject(user.getId().toString());
                identity.setUserAccount(user.getLogin());
                identity.setUserName(StringUtils.defaultIfBlank(user.getName(), user.getLogin()));
                identity.setUserEmail(user.getEmail());
                identity.setUserAvatar(user.getAvatarUrl());
                break;
            }
            case DINGTALK: {
                DingtalkUser user = dingtalkRemote.getUser(provider, code);
                HttpAsserts.isTrue(user != null && StringUtils.isNotBlank(user.getUserId()),
                        FORBIDDEN, "{admin.auth.provider.user.invalid}");
                identity.setExternalSubject(user.subject());
                identity.setUserAccount(user.getUserId());
                identity.setUserName(user.getName());
                identity.setUserEmail(user.getEmail());
                identity.setUserAvatar(user.getAvatar());
                identity.setCorpId(user.getCorpId());
                identity.setMemberId(user.getUserId());
                break;
            }
            case WECHAT: {
                WechatUser user = wechatRemote.getUser(provider, code);
                HttpAsserts.isTrue(user != null && StringUtils.isNotBlank(user.getUserId()),
                        FORBIDDEN, "{admin.auth.provider.user.invalid}");
                identity.setExternalSubject(user.subject());
                identity.setUserAccount(user.getUserId());
                identity.setUserName(user.getName());
                identity.setUserEmail(user.getEmail());
                identity.setUserAvatar(user.getAvatar());
                identity.setCorpId(user.getCorpId());
                identity.setMemberId(user.getUserId());
                break;
            }
            case QQ: {
                QqUser user = qqRemote.getUser(provider, code);
                HttpAsserts.isTrue(user != null && StringUtils.isNotBlank(user.getOpenid()),
                        FORBIDDEN, "{admin.auth.qq.user.invalid}");
                identity.setExternalSubject(user.getOpenid());
                identity.setUserAccount(user.getOpenid());
                identity.setUserName(StringUtils.defaultIfBlank(user.getNickname(), "QQ用户"));
                identity.setUserAvatar(user.getAvatarUrl());
                break;
            }
            case BILIBILI: {
                BilibiliUser user = bilibiliRemote.getUser(provider, code);
                HttpAsserts.isTrue(user != null && StringUtils.isNotBlank(user.getOpenid()),
                        FORBIDDEN, "{admin.auth.bilibili.user.invalid}");
                identity.setExternalSubject(user.getOpenid());
                identity.setUserAccount(user.getOpenid());
                identity.setUserName(StringUtils.defaultIfBlank(user.getName(), "B站用户"));
                identity.setUserAvatar(user.getAvatarUrl());
                break;
            }
            default:
                throw new HttpException(BAD_REQUEST, "{admin.auth.provider.unsupported}");
        }
        return identity;
    }

    private LoginVo issueLogin(SysUser sysUser, SysAuthIdentity identity, ProviderCode providerCode, String deviceId) {
        AccessUserDetails userDetails = AccessUserDetails.newUserDetails();
        userDetails.setAccessStore(true);
        userDetails.setAuthType(SYS.getVal());
        userDetails.setUserId(sysUser.getUserId());
        userDetails.setUsername(sysUser.getUserAccount());
        userDetails.setUserNick(sysUser.getUserName());
        userDetails.setLoginSource(providerCode.getVal());
        userDetails.setDeviceId(deviceId);
        // 需要MFA二次认证
        if (StringUtils.isNotBlank(sysUser.getMfa())) {
            userDetails.setAccessStore(false);
            userDetails.setMfaRequired(true);
            userDetails.setAccessToken(mfaConfiguration.buildMfaToken(sysUser.getUserAccount(), identity.getId(), deviceId));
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
                .desc(providerCode.getVal() + "登录：" + identity.getUserAccount())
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
