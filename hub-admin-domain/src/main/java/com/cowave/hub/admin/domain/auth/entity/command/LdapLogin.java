package com.cowave.hub.admin.domain.auth.entity.command;

import com.cowave.zoo.framework.access.annotation.Sensitive;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class LdapLogin {

    /**
     * 客户端设备标识
     */
    @Pattern(regexp = "^[A-Za-z0-9_-]{16,64}$", message = "{admin.auth.device.invalid}")
    @NotBlank(message = "{admin.auth.device.invalid}")
    private String deviceId;

    /**
     * LDAP 账号
     */
    @NotBlank(message = "{admin.user.account.null}")
    private String userAccount;

    /**
     * LDAP 密码
     */
    @Sensitive
    @NotBlank(message = "{admin.user.passwd.null}")
    private String passWord;
}
