package com.cowave.hub.admin.domain.rbac2.entity.command;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class TenantManagerGrant {

    /**
     * 租户 ID
     */
    @NotNull(message = "{admin.tenant.id.null}")
    @Positive
    private Integer tenantId;

    /**
     * 用户 ID
     */
    @NotNull(message = "{admin.user.id.null}")
    @Positive
    private Integer userId;
}
