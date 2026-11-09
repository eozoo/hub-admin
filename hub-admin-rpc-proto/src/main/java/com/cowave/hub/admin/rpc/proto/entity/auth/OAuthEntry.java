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
 * 三方授权入口
 *
 * @author shanhuiming
 */
@Data
public class OAuthEntry {

    /**
     * 授权提供方编码
     */
    private String oauthProvider;

    /**
     * 授权类型
     */
    private String oauthType;

    /**
     * 授权入口名称
     */
    private String oauthName;

    /**
     * 授权入口图标
     */
    private String oauthIcon;

    /**
     * 授权入口提示
     */
    private String oauthTip;

    /**
     * 入口链接
     */
    private String linkUrl;

    /**
     * 授权地址
     */
    private String authorizeUrl;

    /**
     * OAuth 客户端标识
     */
    private String clientId;
}
