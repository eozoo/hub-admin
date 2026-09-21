package com.cowave.hub.admin.domain.rbac2.entity.vo;

import com.cowave.hub.admin.domain.rbac2.entity.SysTenant;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class TenantOptionsVo {

    /**
     * 租户编码
     */
    private String tenantCode;

    /**
     * 租户名称
     */
    private String tenantName;

    public static TenantOptionsVo fromTenant(SysTenant tenant) {
        TenantOptionsVo vo = new TenantOptionsVo();
        vo.setTenantCode(tenant.getTenantCode());
        vo.setTenantName(tenant.getTenantName());
        return vo;
    }
}
