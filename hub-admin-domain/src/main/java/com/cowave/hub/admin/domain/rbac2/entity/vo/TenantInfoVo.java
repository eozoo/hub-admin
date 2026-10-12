package com.cowave.hub.admin.domain.rbac2.entity.vo;

import com.cowave.hub.admin.domain.rbac2.entity.SysTenant;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class TenantInfoVo extends SysTenant {

    /**
     * Logo附件关联ID
     */
    private Long logoOwnerId;

    public static TenantInfoVo fromTenant(SysTenant tenant) {
        TenantInfoVo vo = new TenantInfoVo();
        BeanUtils.copyProperties(tenant, vo);
        return vo;
    }
}
