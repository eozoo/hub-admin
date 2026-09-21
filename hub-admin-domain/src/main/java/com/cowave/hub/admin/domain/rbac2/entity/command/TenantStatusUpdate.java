package com.cowave.hub.admin.domain.rbac2.entity.command;

import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class TenantStatusUpdate {

    /**
     * 租户 ID
     */
    @NotNull(message = "{admin.tenant.id.null}")
    @Positive
    private Integer tenantId;

    /**
     * 启停状态
     */
    @NotNull(message = "{admin.tenant.status.null}")
    private EnableStatus status;
}
