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

import com.cowave.hub.admin.domain.auth.entity.SysUserToken;
import com.cowave.hub.admin.domain.rbac.entity.dto.PermitScopeDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class ApiTokenCreate {

    /**
     * 令牌名称
     */
    @NotBlank(message = "{admin.token.name.null}")
    private String tokenName;

    /**
     * 到期时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date expireTime;

    /**
     * IP 访问限制
     */
    private String ipRule;

    /**
     * 操作权限与数据范围
     */
    private List<PermitScopeDto> menuScopes = new ArrayList<>();

    public SysUserToken newToken() {
        SysUserToken token = new SysUserToken();
        token.setTokenName(tokenName.trim());
        token.setExpireTime(expireTime);
        token.setIpRule(ipRule);
        return token;
    }

}
