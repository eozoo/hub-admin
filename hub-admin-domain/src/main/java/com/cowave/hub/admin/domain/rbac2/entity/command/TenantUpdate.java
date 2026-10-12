package com.cowave.hub.admin.domain.rbac2.entity.command;

import com.cowave.hub.admin.domain.rbac2.entity.SysTenant;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class TenantUpdate extends TenantCreate {

    /**
     * 租户Id
     */
    @NotNull(message = "{admin.tenant.id.null}")
    @Positive
    private Integer tenantId;

    /**
     * 是否移除现有 Logo，默认保留
     */
    private boolean removeLogo;

    @Override
    public SysTenant newTenant() {
        SysTenant tenant = super.newTenant();
        tenant.setTenantId(tenantId);
        return tenant;
    }
}
