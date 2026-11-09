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
package com.cowave.hub.admin.domain.rbac.entity.command;

import com.cowave.zoo.framework.access.annotation.Sensitive;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.enums.AccountType;
import com.cowave.zoo.tools.Converts;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AccountCreate {

    /**
     * 用户账号
     */
    @NotBlank(message = "{admin.user.account.null}")
    @Size(max = 64)
    private String userAccount;

    /**
     * 初始密码
     */
    @NotBlank(message = "{admin.user.passwd.null}")
    @Sensitive
    private String userPasswd;

    /**
     * 用户名称
     */
    @NotBlank(message = "{admin.user.name.null}")
    @Size(max = 64)
    private String userName;

    /**
     * 账号类型
     */
    @NotNull(message = "{admin.user.type.null}")
    private AccountType userType = AccountType.NORMAL;

    /**
     * 用户花名
     */
    @Size(max = 64)
    private String userNick;

    /**
     * 用户性别
     */
    @Min(0)
    @Max(2)
    private Integer userSex;

    /**
     * 用户电话
     */
    @Size(max = 11)
    private String userPhone;

    /**
     * 用户邮箱
     */
    @Email(message = "{admin.user.email.invalid}")
    @Size(max = 128)
    private String userEmail;

    /**
     * 备注
     */
    @Size(max = 200)
    private String remark;

    public SysUser newUser() {
        SysUser user = Converts.copyProperties(this, SysUser.class);
        user.setUserName(userName.trim());
        user.setUserAccount(userAccount.trim());
        return user;
    }
}
