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
package com.cowave.hub.admin.service.home.impl;

import com.cowave.hub.admin.domain.home.repository.facade.UserDetailsRepositoryFacade;
import com.cowave.hub.admin.domain.home.entity.HubApp;
import com.cowave.hub.admin.domain.home.entity.HubMember;
import com.cowave.hub.admin.domain.home.entity.bo.OAuth2CodeBo;
import com.cowave.hub.admin.domain.home.entity.command.OAuth2CodeReq;
import com.cowave.hub.admin.rpc.proto.entity.auth.command.OAuth2TokenRequest;
import com.cowave.hub.admin.domain.home.entity.vo.OAuth2CodeVo;
import com.cowave.hub.admin.domain.home.repository.facade.HubAppRepositoryFacade;
import com.cowave.hub.admin.domain.home.repository.facade.HubMemberRepositoryFacade;
import com.cowave.hub.admin.domain.home.entity.HubRoleApp;
import com.cowave.hub.admin.domain.rbac.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.sys.enums.OperationStatus;
import com.cowave.hub.admin.domain.rbac.repository.facade.TenantRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.repository.facade.UserRepositoryFacade;
import com.cowave.hub.admin.domain.sys.biz.OperationBiz;
import com.cowave.hub.admin.domain.sys.entity.SysOperation;
import com.cowave.hub.admin.service.home.HomeAppOAuthService;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.framework.access.AccessProperties;
import com.cowave.zoo.framework.access.security.AccessInfo;
import com.cowave.zoo.framework.access.security.AccessUserDetails;
import com.cowave.zoo.framework.access.security.BearerTokenService;
import com.cowave.zoo.framework.helper.redis.RedisHelper;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.cowave.hub.admin.domain.AdminRedisKeys.OAUTH_CODE;
import static com.cowave.hub.admin.domain.auth.enums.AuthType.MEMBER;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.LOGIN_OAUTH;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM_AUTH;
import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;
import static com.cowave.zoo.http.client.constants.HttpCode.FORBIDDEN;

/**
 * @author shanhuiming
 */
@RequiredArgsConstructor
@Service
public class HomeAppOAuthServiceImpl implements HomeAppOAuthService {
    private final BearerTokenService bearerTokenService;
    private final RedisHelper redisHelper;
    private final HubAppRepositoryFacade hubAppRepositoryFacade;
    private final UserRepositoryFacade userRepositoryFacade;
    private final TenantRepositoryFacade tenantRepositoryFacade;
    private final HubMemberRepositoryFacade memberRepositoryFacade;
    private final UserDetailsRepositoryFacade userDetailsRepositoryFacade;
    private final OperationBiz operationBiz;
    private final AccessProperties accessProperties;

    @Override
    public OAuth2CodeVo getClientCode(OAuth2CodeReq codeReq) {
        // 验证应用id
        HubApp oauthApp = hubAppRepositoryFacade.queryByClientId(codeReq.getClientId());
        HttpAsserts.notNull(oauthApp, BAD_REQUEST, "{admin.oauth.name.not.exist}");

        // 所属租户是否允许授权这个应用
        HttpAsserts.equals(String.valueOf(Access.<Integer>tenantId()), oauthApp.getTenantId(),
                FORBIDDEN, "{admin.oauth.tenant.forbidden}");

        // 所属角色是否允许授权这个应用
        List<Integer> roleIdList;
        if (MEMBER.getVal().equals(Access.userDetails().getAuthType())) {
            // member用户
            roleIdList = memberRepositoryFacade.queryMemberRoleIdsByMemberId(Access.userId());
        } else {
            // sys用户
            roleIdList = userRepositoryFacade.queryMemberRoleIds(Access.tenantId(), Access.userId());
        }
        if (!Access.isAdminUser()) {
            List<HubRoleApp> roleAppList = hubAppRepositoryFacade.queryRoleAppsByRoleIdList(roleIdList);
            Set<Integer> appIdSet = Collections.copyToSet(roleAppList, HubRoleApp::getAppId);
            HttpAsserts.isTrue(appIdSet.contains(oauthApp.getId()), FORBIDDEN, "{admin.oauth.role.forbidden}");
        }

        // 校验返回类型
        HttpAsserts.isTrue(StringUtils.equalsIgnoreCase("code", codeReq.getResponseType()),
                BAD_REQUEST, "{admin.oauth.resp.invalid}");

        // 验证授权类型
        HttpAsserts.isTrue(oauthApp.getGrantType().contains("authorization_code"),
                BAD_REQUEST, "{admin.oauth.grant.invalid}");

        // 验证回调地址
        HttpAsserts.isTrue(StringUtils.equalsIgnoreCase(oauthApp.getRedirectUrl(), codeReq.getRedirectUri()),
                BAD_REQUEST, "{admin.oauth.redirect.invalid}");

        // 生成随机code
        String code = UUID.randomUUID().toString().replace("-", "");

        OAuth2CodeBo oAuth2CodeBo = new OAuth2CodeBo();
        oAuth2CodeBo.setTenantId(Access.tenantId());
        oAuth2CodeBo.setUserId(Access.userId());
        oAuth2CodeBo.setUserCode(Access.userCode());
        oAuth2CodeBo.setUserAccount(Access.userAccount());
        oAuth2CodeBo.setDeviceId(Access.userDetails().getDeviceId());
        oAuth2CodeBo.setAuthType(Access.userDetails().getAuthType());
        oAuth2CodeBo.setClientId(codeReq.getClientId());
        oAuth2CodeBo.setState(codeReq.getState());
        oAuth2CodeBo.setRedirectUri(oauthApp.getRedirectUrl());

        // PKCE: 存储 code_challenge 和 method（S256 / plain），在换 token 时验证 code_verifier
        if (StringUtils.isNotBlank(codeReq.getCodeChallenge())) {
            oAuth2CodeBo.setCodeChallenge(codeReq.getCodeChallenge());
            oAuth2CodeBo.setCodeChallengeMethod(
                    StringUtils.defaultIfBlank(codeReq.getCodeChallengeMethod(), "plain"));
        }

        // 绑定用户信息
        redisHelper.putExpire(OAUTH_CODE.formatted(code), oAuth2CodeBo, 60, TimeUnit.SECONDS);
        return new OAuth2CodeVo(code, oauthApp.getClientName(), oauthApp.getAuthScope());
    }

    @Override
    public void clientRedirect(String code, HttpServletResponse response) throws IOException {
        OAuth2CodeBo oAuth2CodeBo = redisHelper.getValue(OAUTH_CODE.formatted(code));
        HttpAsserts.notNull(oAuth2CodeBo, BAD_REQUEST, "{admin.oauth.code.expire}");
        // 回调
        String redirectUrl = oAuth2CodeBo.getRedirectUri();
        redirectUrl += (redirectUrl.contains("?") ? "&" : "?") + "code=" + code + "&state=" + oAuth2CodeBo.getState();
        response.sendRedirect(redirectUrl);
    }

    @Override
    public AccessUserDetails getClientToken(OAuth2TokenRequest tokenReq) {
        // 获取授权code
        OAuth2CodeBo oAuth2CodeBo = redisHelper.getValue(OAUTH_CODE.formatted(tokenReq.getCode()));
        HttpAsserts.notNull(oAuth2CodeBo, BAD_REQUEST, "{admin.oauth.code.expire}");

        // 验证应用id
        HubApp oauthApp = hubAppRepositoryFacade.queryByClientId(tokenReq.getClientId());
        HttpAsserts.notNull(oauthApp, BAD_REQUEST, "{admin.oauth.name.not.exist}");

        // 验证授权码是否发放给该应用（授权码绑定 client_id，防止跨应用使用）
        HttpAsserts.equals(oAuth2CodeBo.getClientId(), tokenReq.getClientId(),
                BAD_REQUEST, "{admin.oauth.client.invalid}");

        // 验证回调地址
        HttpAsserts.isTrue(StringUtils.equalsIgnoreCase(oauthApp.getRedirectUrl(), tokenReq.getRedirectUri()),
                BAD_REQUEST, "{admin.oauth.redirect.invalid}");

        // 验证应用密钥
        HttpAsserts.isTrue(StringUtils.equals(tokenReq.getClientSecret(), oauthApp.getClientSecret()),
                BAD_REQUEST, "{admin.oauth.secret.invalid}");

        // PKCE 校验：用 code_verifier 重新计算 challenge，与授权请求时存储的值比对
        if (StringUtils.isNotBlank(oAuth2CodeBo.getCodeChallenge())) {
            String computedChallenge;
            if ("S256".equalsIgnoreCase(oAuth2CodeBo.getCodeChallengeMethod())) {
                computedChallenge = computeS256Challenge(tokenReq.getCodeVerifier());
            } else {
                // plain: challenge == verifier
                computedChallenge = tokenReq.getCodeVerifier();
            }
            HttpAsserts.isTrue(StringUtils.equals(oAuth2CodeBo.getCodeChallenge(), computedChallenge),
                    BAD_REQUEST, "{admin.oauth.pkce.invalid}");
        }

        // 授权码一次性使用：校验全部通过后立即删除，防止重放
        redisHelper.delete(OAUTH_CODE.formatted(tokenReq.getCode()));

        // 创建令牌
        SysTenant sysTenant = tenantRepositoryFacade.queryById(oAuth2CodeBo.getTenantId());
        HttpAsserts.notNull(sysTenant, BAD_REQUEST, "{admin.oauth.code.expire}");
        HttpAsserts.equals(EnableStatus.ENABLE, sysTenant.getStatus(),
                BAD_REQUEST, "{admin.oauth.code.expire}");
        AccessUserDetails userDetails;
        if (MEMBER.getVal().equals(oAuth2CodeBo.getAuthType())) {
            // 会员身份签发应用令牌
            HubMember hubMember = memberRepositoryFacade.queryByCode(oAuth2CodeBo.getUserCode());
            HttpAsserts.notNull(hubMember, BAD_REQUEST, "{admin.oauth.code.expire}");
            HttpAsserts.equals(String.valueOf(sysTenant.getTenantId()), hubMember.getTenantId(),
                    BAD_REQUEST, "{admin.oauth.code.expire}");
            userDetails = userDetailsRepositoryFacade.queryMemberDetails(sysTenant, hubMember);
        } else {
            SysUser sysUser = userRepositoryFacade.queryAccountById(oAuth2CodeBo.getUserId());
            HttpAsserts.notNull(sysUser, BAD_REQUEST, "{admin.oauth.code.expire}");
            HttpAsserts.equals(EnableStatus.ENABLE, sysUser.getUserStatus(),
                    BAD_REQUEST, "{admin.oauth.code.expire}");
            userDetails = userDetailsRepositoryFacade.queryUserDetails(sysTenant, sysUser, false);
        }
        HttpAsserts.notNull(userDetails, BAD_REQUEST, "{admin.oauth.code.expire}");
        // 授权码绑定原账号及来源设备，签发时由框架检查来源设备是否仍在线
        HttpAsserts.equals(oAuth2CodeBo.getUserAccount(), userDetails.getUsername(),
                BAD_REQUEST, "{admin.oauth.code.expire}");
        userDetails.setDeviceId(oAuth2CodeBo.getDeviceId());
        userDetails.setOauthId(oauthApp.getClientId());
        userDetails.setOauthName(oauthApp.getClientName());
        // 授权访问的应用列表
        List<String> apps = new ArrayList<>();
        // 申请方（oauthId）
        apps.add(oauthApp.getClientId());
        // 签发方（hub-admin）
        String selfAppId = accessProperties.oauthAppId();
        if (StringUtils.isNotBlank(selfAppId)) {
            apps.add(selfAppId);
        }
        // TODO 其它授权访问的应用
        userDetails.setApps(apps);
        bearerTokenService.assignOauthToken(userDetails);

        // 授权日志
        SysOperation sysOperation = new SysOperation();
        sysOperation.setOpStatus(OperationStatus.SUCCESS);
        sysOperation.setOpModule(SYSTEM);
        sysOperation.setOpType(SYSTEM_AUTH);
        sysOperation.setOpAction(LOGIN_OAUTH);
        sysOperation.setOpDesc("授权应用'" + oauthApp.getClientName() + "'访问");
        sysOperation.setAccess(new AccessInfo(userDetails));
        sysOperation.setIp(Access.accessIp());
        sysOperation.setUrl(Access.accessMethod() + " " + Access.accessUrl());
        sysOperation.setOpTime(Access.accessTime());
        operationBiz.save(sysOperation);
        return userDetails;
    }

    @Override
    public AccessUserDetails refreshClientToken(String refreshToken) {
        return bearerTokenService.refreshOauthToken(refreshToken);
    }

    @Override
    public void revokeClientToken(String tenantCode, String userAccount, String appId) {
        bearerTokenService.revokeOauthToken(userAccount, tenantCode, appId);
    }

    /**
     * PKCE S256: code_challenge = BASE64URL(SHA256(code_verifier))
     */
    private String computeS256Challenge(String codeVerifier) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(codeVerifier.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }
}
