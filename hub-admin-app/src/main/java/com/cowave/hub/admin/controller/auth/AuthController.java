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

import com.cowave.zoo.framework.access.annotation.AnonymousGetMapping;
import com.cowave.zoo.framework.access.annotation.AnonymousPostMapping;
import com.cowave.zoo.http.client.response.Response;
import com.cowave.hub.admin.service.auth.AuthService;
import com.cowave.hub.admin.service.auth.support.CaptchaService;
import com.cowave.hub.admin.domain.auth.entity.command.MfaLogin;
import com.cowave.hub.admin.domain.auth.entity.vo.AuthVo;
import com.cowave.hub.admin.domain.auth.entity.vo.LoginVo;
import com.cowave.hub.admin.domain.auth.entity.command.RefreshTokenCommand;
import com.cowave.hub.admin.domain.auth.entity.vo.CaptchaVo;
import com.cowave.hub.admin.domain.auth.entity.command.UserLogin;
import com.cowave.hub.admin.domain.auth.entity.command.UserRegister;
import com.cowave.hub.admin.domain.auth.entity.query.OnlineQuery;
import com.cowave.hub.admin.domain.auth.entity.vo.OnlineVo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.Email;
import java.io.IOException;

/**
 * 登录鉴权
 * @order 9
 * @author shanhuiming
 */
@RequiredArgsConstructor
@Validated
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final CaptchaService captchaService;
    private final AuthService authService;

    /**
     * 验证码
     */
    @AnonymousGetMapping("/public/captcha")
    public Response<CaptchaVo> captcha() throws IOException {
        return Response.success(captchaService.captcha());
    }

    /**
     * 邮箱验证码
     *
     * @param email 接收验证码的邮箱
     */
    @AnonymousGetMapping("/public/captcha/email")
    public Response<Void> captchaEmail(
            @Email(message = "{admin.user.email.invalid}")
            @NotNull(message = "{admin.user.email.null}") String email) {
        captchaService.captchaEmail(email);
        return Response.success();
    }

    /**
     * 注册
     */
    @AnonymousPostMapping("/public/register")
    public Response<String> register(@Validated @RequestBody UserRegister userRegister) {
        captchaService.validEmail(userRegister.getUserEmail(), userRegister.getCaptcha());
        return Response.success(authService.register(userRegister));
    }

    /**
     * 登录
     */
    @AnonymousPostMapping("/public/login")
    public Response<LoginVo> login(@Validated @RequestBody UserLogin login) {
        captchaService.validCaptcha(login.getCaptchaId(), login.getCaptcha());
        return Response.success(authService.login(login.getUserAccount(), login.getPassWord(), login.getDeviceId()));
    }

    /**
     * MFA认证
     */
    @AnonymousPostMapping("/public/mfa")
    public Response<LoginVo> mfa(@Validated @RequestBody MfaLogin login) {
        return Response.success(authService.mfa(login.getMfaToken(), login.getMfaCode(), login.getDeviceId()));
    }

    /**
     * 令牌刷新
     */
    @AnonymousPostMapping("/public/refresh")
    public Response<LoginVo> refresh(@Validated @RequestBody RefreshTokenCommand command) throws Exception {
        return Response.success(authService.refresh(command.getRefreshToken()));
    }

    /**
     * 退出
     */
    @DeleteMapping("/logout")
    public Response<Void> logout() throws IOException {
        authService.logout();
        return Response.success();
    }

    /**
     * 登录信息
     */
    @GetMapping("/info")
    public Response<AuthVo> getAuth() throws Exception {
        return Response.success(authService.getAuth());
    }

    /**
     * 在线用户
     */
    @PreAuthorize("@permits.hasPermit('monitor:online:query')")
    @PostMapping("/online")
    public Response<Response.Page<OnlineVo>> onlineList(@RequestBody OnlineQuery query) {
        return Response.success(authService.onlineList(query));
    }

    /**
     * 撤销Access令牌
     *
     * @param id Access令牌id
     * @param account 用户账号
     * @param deviceId 登录设备id
     */
    @PreAuthorize("@permits.hasPermit('monitor:online:force')")
    @DeleteMapping("/access")
    public Response<Void> revokeAccess(@NotNull(message = "{admin.auth.token.id.null}") String id,
                                       @NotNull(message = "{admin.user.account.null}") String account,
                                       @NotBlank(message = "{admin.auth.device.null}") String deviceId) {
        authService.revokeAccess(account, deviceId, id);
        return Response.success();
    }

    /**
     * 撤销Refresh令牌
     *
     * @param account 用户账号
     * @param deviceId 登录设备id
     */
    @PreAuthorize("@permits.hasPermit('monitor:online:force')")
    @DeleteMapping("/refresh")
    public Response<Void> revokeRefresh(@NotNull(message = "{admin.user.account.null}") String account,
                                        @NotBlank(message = "{admin.auth.device.null}") String deviceId) {
        authService.revokeRefresh(account, deviceId);
        return Response.success();
    }
}
