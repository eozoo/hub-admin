package com.cowave.hub.admin.domain.rbac2.entity.query;

import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac2.enums.TenantType;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class TenantQuery {

    /**
     * 租户编码或名称
     */
    private String keyword;

    /**
     * 租户类型
     */
    private TenantType tenantType;

    /**
     * 启停状态
     */
    private EnableStatus status;
}
