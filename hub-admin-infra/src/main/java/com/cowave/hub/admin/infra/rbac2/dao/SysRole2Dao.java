package com.cowave.hub.admin.infra.rbac2.dao;

import com.cowave.hub.admin.domain.rbac2.entity.pto.RoleNamePto;
import com.cowave.zoo.tools.Collections;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.rbac2.entity.SysRole;
import com.cowave.hub.admin.domain.rbac2.repository.SysRoleRepository;
import com.cowave.hub.admin.infra.rbac2.mapper.SysRole2Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
public class SysRole2Dao extends ServiceImpl<SysRole2Mapper, SysRole> implements SysRoleRepository {

    @Override
    public Integer queryManagerRoleId(Integer tenantId) {
        return lambdaQuery()
                .select(SysRole::getRoleId)
                .eq(SysRole::getTenantId, tenantId)
                .eq(SysRole::getRoleCode, "sysAdmin")
                .eq(SysRole::getRoleStatus, 1)
                .oneOpt().map(SysRole::getRoleId).orElse(null);
    }

    @Override
    public Integer queryVisitorRoleId(Integer tenantId) {
        return lambdaQuery()
                .select(SysRole::getRoleId)
                .eq(SysRole::getTenantId, tenantId)
                .eq(SysRole::getRoleCode, "visitor")
                .eq(SysRole::getRoleStatus, 1)
                .oneOpt().map(SysRole::getRoleId).orElse(null);
    }

    @Override
    public List<String> queryRoleCodes(Integer tenantId, Integer userId) {
        return baseMapper.selectRoleCodes(tenantId, userId);
    }

    @Override
    public List<String> queryRoleNames(Integer tenantId, Integer userId) {
        return baseMapper.selectRoleNames(tenantId, userId);
    }

    @Override
    public List<RoleNamePto> queryRoleOptions(Integer tenantId) {
        return Collections.copyToList(lambdaQuery().select(SysRole::getRoleId, SysRole::getRoleName)
                .eq(SysRole::getTenantId, tenantId).eq(SysRole::getRoleStatus, 1)
                .orderByAsc(SysRole::getRoleId).list(), RoleNamePto::fromRole);
    }

    @Override
    public List<RoleNamePto> queryRoleOptions(Integer tenantId, List<Integer> ids) {
        return ids.isEmpty() ? List.of() : Collections.copyToList(lambdaQuery()
                .select(SysRole::getRoleId, SysRole::getRoleName)
                .eq(SysRole::getTenantId, tenantId).in(SysRole::getRoleId, ids).list(), RoleNamePto::fromRole);
    }

}
