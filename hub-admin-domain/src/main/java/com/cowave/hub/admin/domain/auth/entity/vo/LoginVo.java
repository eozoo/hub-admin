/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.cowave.hub.admin.domain.auth.entity.vo;

import com.cowave.hub.admin.domain.auth.entity.SysAuthIdentity;
import com.cowave.zoo.framework.access.security.AccessUserDetails;
import com.cowave.zoo.framework.access.annotation.Sensitive;
import com.cowave.hub.admin.domain.auth.enums.ProviderType;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class LoginVo {

    /**
     * Access Token或MFA临时令牌
     */
    @Sensitive
    private String accessToken;

    /**
     * Refresh Token，MFA第一阶段为空
     */
    @Sensitive
    private String refreshToken;

    /**
     * 是否需要MFA二次认证
     */
    private boolean mfaRequired;

    /**
     * 是否需要注册本地账号
     */
    private boolean registerRequired;

    /**
     * 注册凭证
     */
    @Sensitive
    private String registerToken;

    /**
     * 注册类型
     */
    private ProviderType registerType;

    /**
     * 注册账号
     */
    private String registerAccount;

    /**
     * 注册名称
     */
    private String registerName;

    public static LoginVo from(AccessUserDetails userDetails) {
        LoginVo loginVo = new LoginVo();
        loginVo.setAccessToken(userDetails.getAccessToken());
        loginVo.setRefreshToken(userDetails.getRefreshToken());
        loginVo.setMfaRequired(userDetails.isMfaRequired());
        return loginVo;
    }

    public static LoginVo fromRegister(SysAuthIdentity identity, String registerToken) {
        LoginVo loginVo = new LoginVo();
        loginVo.setRegisterRequired(true);
        loginVo.setRegisterToken(registerToken);
        loginVo.setRegisterType(identity.getIdentityType());
        loginVo.setRegisterAccount(identity.getUserAccount());
        loginVo.setRegisterName(identity.getUserName());
        return loginVo;
    }
}
