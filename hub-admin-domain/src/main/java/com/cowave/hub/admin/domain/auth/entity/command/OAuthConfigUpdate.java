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
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * OAuth认证方配置修改
 *
 * @author shanhuiming
 */
@Getter
@Setter
public class OAuthConfigUpdate {

    /**
     * 客户端ID
     */
    private String clientId;

    /**
     * 客户端密钥
     */
    @Sensitive
    private String clientSecret;

    /**
     * 授权服务地址
     */
    private String authUrl;

    /**
     * 回调地址
     */
    private String redirectUrl;

    /**
     * 授权范围
     */
    private String authScope;

    /**
     * 企业id
     */
    private String corpId;

    /**
     * 企业应用id
     */
    private Long agentId;

    /**
     * 状态
     */
    @NotNull(message = "{admin.auth.oauth.status.null}")
    private EnableStatus status;
}
