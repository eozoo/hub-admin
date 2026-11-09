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
package com.cowave.hub.admin.controller.auth;

import com.cowave.hub.admin.domain.auth.enums.ProviderCode;
import com.cowave.hub.admin.domain.auth.entity.command.LdapBind;

import cn.hutool.core.lang.tree.Tree;
import com.cowave.zoo.http.client.asserts.I18Messages;
import com.cowave.zoo.http.client.response.HttpResponse;
import com.cowave.zoo.http.client.response.Response;
import com.cowave.hub.admin.domain.auth.entity.vo.UserProfileVo;
import com.cowave.hub.admin.domain.auth.entity.command.ApiTokenCreate;
import com.cowave.hub.admin.domain.auth.entity.command.MfaBind;
import com.cowave.hub.admin.domain.auth.entity.command.MfaDisable;
import com.cowave.hub.admin.domain.auth.entity.command.PasswdReset;
import com.cowave.hub.admin.domain.auth.entity.command.ProfileUpdate;
import com.cowave.hub.admin.domain.auth.entity.vo.ApiTokenVo;
import com.cowave.hub.admin.domain.auth.entity.vo.MfaVo;
import com.cowave.hub.admin.domain.auth.entity.vo.IdentityBindingVo;
import com.cowave.hub.admin.service.auth.ApiTokenService;
import com.cowave.hub.admin.service.auth.LdapService;
import com.cowave.hub.admin.service.auth.OAuthService;
import com.cowave.hub.admin.service.auth.ProfileService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.cowave.zoo.http.client.constants.HttpCode.UNAUTHORIZED;

/**
 * 个人信息
 * @order 12
 * @author shanhuiming
 */
@RequiredArgsConstructor
@Validated
@RestController
@RequestMapping("/api/v1/profile")
public class ProfileController {
    private final ProfileService profileService;
    private final LdapService ldapService;
    private final OAuthService oauthService;
    private final ApiTokenService apiTokenService;

    /**
     * 详情
     */
    @GetMapping
    public Response<UserProfileVo> info() throws Exception {
        return Response.success(profileService.info());
    }

    /**
     * 修改
     */
    @PatchMapping
    public Response<Void> update(@Validated @RequestBody ProfileUpdate profile) throws Exception {
        profileService.update(profile);
        return Response.success();
    }

    /**
     * 重置密码
     */
    @PatchMapping(value = {"/passwd"})
    public HttpResponse<Response<Void>> resetPasswd(@Validated @RequestBody PasswdReset passwdReset) {
        profileService.resetPasswd(passwdReset);
        return HttpResponse.body(UNAUTHORIZED, Response.msg(UNAUTHORIZED,
                I18Messages.translateIfNeed("{admin.auth.passwd.reset}")));
    }

    /**
     * MFA获取
     */
    @GetMapping("/mfa")
    public Response<MfaVo> generateMfa() {
        return Response.success(profileService.generateMfa());
    }

    /**
     * MFA绑定
     */
    @PatchMapping("/mfa/enable")
    public Response<Void> enableMfa(@Validated @RequestBody MfaBind mfaBind) {
        profileService.enableMfa(mfaBind);
        return Response.success();
    }

    /**
     * MFA解除
     */
    @PatchMapping("/mfa/disable")
    public Response<Void> disableMfa(@Validated @RequestBody MfaDisable mfaDisable) {
        profileService.disableMfa(mfaDisable);
        return Response.success();
    }

    /**
     * Api令牌权限集
     */
    @GetMapping("/api/permits")
    public Response<List<Tree<Integer>>> getApiTree() {
        return Response.success(apiTokenService.getApiTree());
    }

    /**
     * Api令牌列表
     */
    @GetMapping("/api/token")
    public Response<List<ApiTokenVo>> listApiToken() {
        return Response.success(apiTokenService.listApiToken());
    }

    /**
     * 创建Api令牌
     */
    @PostMapping("/api/token")
    public Response<String> createApiToken(@Validated @RequestBody ApiTokenCreate tokenCreate) {
        return Response.success(apiTokenService.createApiToken(tokenCreate));
    }

    /**
     * 删除Api令牌
     *
     * @param tokenId 令牌id
     */
    @DeleteMapping("/api/token/{tokenId}")
    public Response<Void> deleteApiToken(@PathVariable Integer tokenId) {
        apiTokenService.deleteApiToken(tokenId);
        return Response.success();
    }

    /**
     * 获取账号绑定信息
     */
    @GetMapping("/identities")
    public Response<List<IdentityBindingVo>> identities() {
        return Response.success(profileService.identities());
    }

    /**
     * LDAP账号绑定
     */
    @PostMapping("/ldap/bind")
    public Response<IdentityBindingVo> bindIdentity(@Validated @RequestBody LdapBind ldapBind) {
        return Response.success(ldapService.bindIdentity(ldapBind));
    }

    /**
     * OAuth账号绑定
     *
     * @param providerCode 认证方编码
     */
    @PostMapping("/oauth/bind/{providerCode}")
    public Response<String> bindIdentity(@PathVariable String providerCode) {
        return Response.success(oauthService.bindIdentity(ProviderCode.of(providerCode)));
    }

    /**
     * OAuth绑定回调
     *
     * @param providerCode 认证方编码
     * @param code 授权码
     * @param state OAuth状态校验串
     */
    @GetMapping("/oauth/callback/{providerCode}")
    public Response<IdentityBindingVo> bindCallback(@PathVariable String providerCode,
                                                    @NotBlank(message = "{admin.auth.code.null}") String code,
                                                    @NotBlank(message = "{admin.auth.state.null}") String state) {
        return Response.success(oauthService.bindCallback(ProviderCode.of(providerCode), code, state));
    }
}
