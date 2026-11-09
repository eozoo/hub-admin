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
