package com.cowave.hub.admin.domain.auth.entity.bo;

import com.cowave.hub.admin.domain.auth.entity.SysAuthIdentity;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class IdentityRegister {

    /**
     * 身份信息
     */
    private SysAuthIdentity identity;

    /**
     * 设备id
     */
    private String deviceId;

    public static IdentityRegister from(SysAuthIdentity identity, String deviceId) {
        IdentityRegister register = new IdentityRegister();
        register.setIdentity(identity);
        register.setDeviceId(deviceId);
        return register;
    }
}
