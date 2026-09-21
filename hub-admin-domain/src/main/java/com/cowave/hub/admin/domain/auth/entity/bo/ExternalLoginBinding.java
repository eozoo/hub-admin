package com.cowave.hub.admin.domain.auth.entity.bo;

import com.cowave.hub.admin.domain.auth.entity.SysAuthIdentity;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class ExternalLoginBinding {

    /**
     * 待绑定的外部身份
     */
    private SysAuthIdentity identity;

    /**
     * 发起登录的设备
     */
    private String deviceId;

    /**
     * 创建绑定上下文
     */
    public static ExternalLoginBinding from(SysAuthIdentity identity, String deviceId) {
        ExternalLoginBinding binding = new ExternalLoginBinding();
        binding.setIdentity(identity);
        binding.setDeviceId(deviceId);
        return binding;
    }
}
