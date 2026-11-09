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
package com.cowave.hub.admin.rpc.proto.entity.auth;

import lombok.Data;

/**
 * @author shanhuiming
 */
@Data
public class OAuthAppCard {

    /**
     * 应用导航id
     */
    private Integer id;

    /**
     * 卡片名称
     */
    private String cardName;

    /**
     * 卡片图标
     */
    private String cardIcon;

    /**
     * 应用类型
     */
    private String appType;

    /**
     * 应用链接
     */
    private String linkUrl;

    /**
     * OAuth 客户端名称
     */
    private String clientName;

    /**
     * OAuth 客户端标识
     */
    private String clientId;

    /**
     * 授权回调地址
     */
    private String redirectUrl;
}
