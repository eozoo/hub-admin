package com.cowave.hub.admin.domain.rbac2.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.rbac2.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac2.entity.SysTenantUser;
import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysTenantRepositoryFacade;

/**
 * @author shanhuiming
 */
public interface SysTenantRepository extends SysTenantRepositoryFacade, IService<SysTenant> {

    /**
     * 编码冲突校验
     */
    boolean conflictByCode(String tenantCode);

    /**
     * 初始化租户数据
     */
    void initializeTenant(SysTenant tenant);

    /**
     * 修改租户资料
     */
    boolean updateTenant(SysTenant tenant);

    /**
     * 修改租户状态
     */
    void updateTenantStatus(SysTenant tenant, EnableStatus status);

    /**
     * 加入或恢复租户成员
     */
    int joinMember(SysTenantUser member);

    /**
     * 原子增加人数，返回影响行数；达到上限时返回0
     */
    int incrementUserCount(Integer tenantId);

    /**
     * 创建租户成员关系
     */
    void createMember(SysTenantUser member);

}
