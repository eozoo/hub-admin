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
package com.cowave.hub.admin.domain.auth.entity;

import com.cowave.zoo.framework.access.annotation.Sensitive;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import com.cowave.hub.admin.domain.auth.enums.ProviderType;
import com.cowave.hub.admin.domain.auth.enums.ProviderCode;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 全局认证提供方
 *
 * @author shanhuiming
 */
@Getter
@Setter
@TableName(autoResultMap = true)
public class SysAuthProvider {

    /**
     * 认证方id
     */
    @TableId(type = IdType.AUTO)
    private Integer providerId;

    /**
     * 认证方编码，如gitlab、wechat
     */
    private ProviderCode providerCode;

    /**
     * 认证方类型，如oauth、oidc、saml、link
     */
    private ProviderType providerType;

    /**
     * 登录入口名称
     */
    private String providerName;

    /**
     * 登录入口图标
     */
    private String providerIcon;

    /**
     * 登录入口提示
     */
    private String providerTip;

    /**
     * 登录入口排序
     */
    private Integer providerSort;

    /**
     * 直接跳转地址，link类型使用
     */
    private String linkUrl;

    /**
     * OAuth客户端id
     */
    private String clientId;

    /**
     * OAuth客户端密钥
     */
    @Sensitive
    private String clientSecret;

    /**
     * OAuth完整授权地址
     */
    private String authUrl;

    /**
     * OAuth应用回调地址
     */
    private String redirectUrl;

    /**
     * OAuth授权类型
     */
    private String grantType;

    /**
     * OAuth响应类型
     */
    private String responseType;

    /**
     * OAuth授权范围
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
     * 状态 0关闭 1开启
     */
    private EnableStatus status;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private String createBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private Date createTime;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    public String buildAuthorizeUrl(String state) {
        String clientIdParameter = providerCode == ProviderCode.WECHAT ? "appid" : "client_id";
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(authUrl)
                .replaceQueryParam(clientIdParameter, "{clientId}")
                .replaceQueryParam(providerCode == ProviderCode.BILIBILI ? "gourl" : "redirect_uri", "{redirectUri}")
                .replaceQueryParam("response_type", "{responseType}")
                .replaceQueryParam("state", "{state}");
        Map<String, String> parameters = new HashMap<>();
        parameters.put("clientId", clientId);
        parameters.put("redirectUri", redirectUrl);
        parameters.put("responseType", responseType);
        parameters.put("state", state);
        if (StringUtils.isNotBlank(authScope)) {
            builder.replaceQueryParam("scope", "{scope}");
            parameters.put("scope", authScope);
        }
        if (providerCode == ProviderCode.WECHAT) {
            builder.replaceQueryParam("agentid", "{agentId}");
            parameters.put("agentId", String.valueOf(agentId));
        } else if (providerCode == ProviderCode.DINGTALK) {
            builder.replaceQueryParam("prompt", "consent");
        }
        return builder.encode(StandardCharsets.UTF_8).buildAndExpand(parameters).toUriString();
    }
}
