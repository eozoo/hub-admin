/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.cowave.hub.admin.domain.rbac2.repository.facade;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.rbac2.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac2.entity.SysTenantUser;
import com.cowave.hub.admin.domain.rbac2.entity.pto.TenantAccessPto;
import com.cowave.hub.admin.domain.rbac2.entity.query.TenantQuery;
import com.cowave.hub.admin.domain.rbac2.entity.vo.TenantManagerVo;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysTenantRepositoryFacade {

    /**
     * 列表查询
     */
    List<SysTenant> queryList();

    /**
     * 分页查询
     */
    Page<SysTenant> queryPage(TenantQuery query, long pageIndex, long pageSize);

    /**
     * id查询
     */
    SysTenant queryById(Integer tenantId);

    /**
     * 分页查询管理员
     */
    Page<TenantManagerVo> queryManagers(Integer tenantId, long pageIndex, long pageSize);

    /**
     * 查询租户成员关系
     */
    SysTenantUser queryMember(Integer tenantId, Integer userId);

    /**
     * 查询公共访客租户
     */
    SysTenant queryPublicTenant();

    /**
     * 查询登录租户上下文
     */
    TenantAccessPto queryLoginTenant(Integer userId);

    /**
     * 查询用户在指定租户的有效成员关系
     */
    TenantAccessPto queryTenantAccess(Integer userId, Integer tenantId);

}
