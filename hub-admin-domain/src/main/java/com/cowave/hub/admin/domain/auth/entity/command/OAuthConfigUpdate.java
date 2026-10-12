package com.cowave.hub.admin.domain.auth.entity.command;

import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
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
