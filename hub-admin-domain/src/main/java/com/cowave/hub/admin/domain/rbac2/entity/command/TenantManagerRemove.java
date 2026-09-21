package com.cowave.hub.admin.domain.rbac2.entity.command;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class TenantManagerRemove {

    /**
     * 租户 ID
     */
    @NotNull(message = "{admin.tenant.id.null}")
    @Positive
    private Integer tenantId;

    /**
     * 全局用户 ID
     */
    @NotEmpty(message = "{admin.user.ids.null}")
    private List<@NotNull @Positive Integer> userIds;
}
