/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.cowave.hub.admin.infra.rbac2.dao;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.rbac2.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac2.entity.SysTenantUser;
import com.cowave.hub.admin.domain.rbac2.entity.pto.TenantAccessPto;
import com.cowave.hub.admin.domain.rbac2.entity.query.TenantQuery;
import com.cowave.hub.admin.domain.rbac2.entity.vo.TenantManagerVo;
import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac2.enums.TenantType;
import com.cowave.hub.admin.domain.rbac2.repository.SysTenantRepository;
import com.cowave.hub.admin.infra.rbac2.mapper.SysTenant2Mapper;
import com.cowave.hub.admin.infra.rbac2.mapper.SysTenantUserMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author shanhuiming
 */
@RequiredArgsConstructor
@Repository
public class SysTenant2Dao extends ServiceImpl<SysTenant2Mapper, SysTenant> implements SysTenantRepository {
    private final SysTenantUserMapper tenantUserMapper;

    @Override
    public List<SysTenant> queryTenantOptions() {
        return lambdaQuery()
                .eq(SysTenant::getStatus, EnableStatus.ENABLE)
                .orderByAsc(SysTenant::getTenantId)
                .list();
    }

    @Override
    public Page<SysTenant> queryList(TenantQuery query, long pageIndex, long pageSize) {
        return lambdaQuery()
                .and(StringUtils.isNotBlank(query.getKeyword()), wrapper -> wrapper
                        .like(SysTenant::getTenantCode, query.getKeyword())
                        .or().like(SysTenant::getTenantName, query.getKeyword()))
                .eq(query.getTenantType() != null, SysTenant::getTenantType, query.getTenantType())
                .eq(query.getStatus() != null, SysTenant::getStatus, query.getStatus())
                .orderByDesc(SysTenant::getTenantId)
                .page(new Page<>(pageIndex, pageSize));
    }

    @Override
    public SysTenant queryById(Integer tenantId) {
        return getById(tenantId);
    }

    @Override
    public Page<TenantManagerVo> queryListManager(Integer tenantId, long pageIndex, long pageSize) {
        return baseMapper.queryListManager(new Page<>(pageIndex, pageSize), tenantId);
    }

    @Override
    public SysTenantUser queryMember(Integer tenantId, Integer userId) {
        return tenantUserMapper.selectOne(new LambdaQueryWrapper<SysTenantUser>()
                .eq(SysTenantUser::getTenantId, tenantId)
                .eq(SysTenantUser::getUserId, userId));
    }

    @Override
    public boolean conflictByCode(String tenantCode) {
        return baseMapper.existsByCode(tenantCode) > 0;
    }

    @Override
    public void initializeTenant(SysTenant tenant) {
        baseMapper.initializeTenant(tenant.getTenantId(), tenant.getCreateBy(), tenant.getCreateTime());
    }

    @Override
    public boolean updateTenant(SysTenant tenant) {
        return lambdaUpdate()
                .eq(SysTenant::getTenantId, tenant.getTenantId())
                .le(tenant.getUserLimit() > 0, SysTenant::getUserCount, tenant.getUserLimit())
                .set(SysTenant::getTenantName, tenant.getTenantName())
                .set(SysTenant::getTenantLogo, tenant.getTenantLogo())
                .set(SysTenant::getTenantDomain, tenant.getTenantDomain())
                .set(SysTenant::getUserLimit, tenant.getUserLimit())
                .set(SysTenant::getExpireTime, tenant.getExpireTime())
                .set(SysTenant::getTitle, tenant.getTitle())
                .set(SysTenant::getTenantUser, tenant.getTenantUser())
                .set(SysTenant::getTenantAddr, tenant.getTenantAddr())
                .set(SysTenant::getTenantPhone, tenant.getTenantPhone())
                .set(SysTenant::getTenantEmail, tenant.getTenantEmail())
                .set(SysTenant::getRemark, tenant.getRemark())
                .set(SysTenant::getUpdateBy, tenant.getUpdateBy())
                .set(SysTenant::getUpdateTime, tenant.getUpdateTime())
                .update();
    }

    @Override
    public void updateTenantStatus(SysTenant tenant, EnableStatus status) {
        lambdaUpdate()
                .eq(SysTenant::getTenantId, tenant.getTenantId())
                .set(SysTenant::getStatus, status)
                .set(SysTenant::getUpdateBy, tenant.getUpdateBy())
                .set(SysTenant::getUpdateTime, tenant.getUpdateTime())
                .update();
    }

    @Override
    public int joinMember(SysTenantUser member) {
        return tenantUserMapper.joinMember(member.getTenantId(),
                member.getUserId(), member.getUserCode(), member.getCreateBy(), member.getJoinTime());
    }

    @Override
    public int incrementUserCount(Integer tenantId) {
        return baseMapper.incrementUserCount(tenantId);
    }

    @Override
    public SysTenant queryPublicTenant() {
        return lambdaQuery()
                .eq(SysTenant::getTenantType, TenantType.PUBLIC)
                .eq(SysTenant::getStatus, EnableStatus.ENABLE)
                .eq(SysTenant::getIsDelete, 0)
                .one();
    }

    @Override
    public TenantAccessPto queryLoginTenant(Integer userId) {
        return tenantUserMapper.selectLoginTenant(userId);
    }

    @Override
    public TenantAccessPto queryTenantAccess(Integer userId, Integer tenantId) {
        return tenantUserMapper.selectTenantAccess(userId, tenantId);
    }

    @Override
    public void createMember(SysTenantUser member) {
        tenantUserMapper.insert(member);
    }

}
