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
package com.cowave.hub.admin.domain.auth.entity.command;

import com.cowave.zoo.framework.access.annotation.Sensitive;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class UserLogin {

    /**
     * 客户端设备标识
     */
    @Pattern(regexp = "^[A-Za-z0-9_-]{16,64}$", message = "{admin.auth.device.invalid}")
    @NotBlank(message = "{admin.auth.device.invalid}")
    private String deviceId;

    /**
     * 用户名
     */
	@NotBlank(message = "{admin.user.account.null}")
    private String userAccount;

    /**
     * 用户密码
     */
    @Sensitive
    @NotBlank(message = "{admin.user.passwd.null}")
    private String passWord;

    /**
     * 验证码
     */
    private String captcha;

    /**
     * 验证码Id
     */
    private String captchaId;
}
