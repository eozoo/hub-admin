package com.cowave.hub.admin.domain.auth.entity.command;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class LdapLogin extends LdapBind {

    /**
     * 客户端设备标识
     */
    @NotBlank(message = "{admin.auth.device.null}")
    private String deviceId;

}
