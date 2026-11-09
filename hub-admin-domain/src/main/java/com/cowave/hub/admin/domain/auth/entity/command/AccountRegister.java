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
import com.cowave.hub.admin.domain.auth.enums.ProviderType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AccountRegister {

    /**
     * 客户端设备标识
     */
    @NotBlank(message = "{admin.auth.device.null}")
    private String deviceId;

    /**
     * 注册凭证
     */
    @Sensitive
    @NotBlank(message = "{admin.auth.register.expired}")
    private String registerToken;

    /**
     * 注册类型
     */
    @NotNull(message = "{admin.auth.register.expired}")
    private ProviderType registerType;

    /**
     * 用户账号
     */
    @NotBlank(message = "{admin.user.account.null}")
    @Pattern(regexp = "^[A-Za-z][A-Za-z0-9_]{2,19}$", message = "{admin.auth.register.account.invalid}")
    private String userAccount;

    /**
     * 用户名称
     */
    @NotBlank(message = "{admin.user.name.null}")
    @Size(max = 64, message = "{admin.auth.register.name.invalid}")
    private String userName;

    /**
     * 用户密码
     */
    @Sensitive
    @NotBlank(message = "{admin.user.passwd.null}")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$", message = "{admin.auth.register.passwd.invalid}")
    private String passWord;

}
