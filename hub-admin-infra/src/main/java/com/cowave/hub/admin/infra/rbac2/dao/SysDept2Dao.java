package com.cowave.hub.admin.infra.rbac2.dao;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cowave.hub.admin.domain.rbac2.entity.SysDeptDiagram;
import com.cowave.hub.admin.infra.rbac2.mapper.SysDeptDiagram2Mapper;
import lombok.RequiredArgsConstructor;

import com.cowave.hub.admin.domain.rbac2.entity.pto.DeptNamePto;
import com.cowave.zoo.tools.Collections;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.rbac2.entity.SysDept;
import com.cowave.hub.admin.domain.rbac2.entity.pto.UserDeptPto;
import com.cowave.hub.admin.domain.rbac2.repository.SysDeptRepository;
import com.cowave.hub.admin.infra.rbac2.mapper.SysDept2Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class SysDept2Dao extends ServiceImpl<SysDept2Mapper, SysDept> implements SysDeptRepository {
    private final SysDeptDiagram2Mapper deptDiagramMapper;

    @Override
    public List<UserDeptPto> queryUserDepts(Integer tenantId, Integer userId) {
        return baseMapper.selectUserDepts(tenantId, userId);
    }

    @Override
    public List<DeptNamePto> queryDeptOptions(Integer tenantId) {
        return Collections.copyToList(lambdaQuery().select(SysDept::getDeptId, SysDept::getDeptName)
                .eq(SysDept::getTenantId, tenantId).eq(SysDept::getDeptStatus, 1)
                .orderByAsc(SysDept::getDeptId).list(), DeptNamePto::fromDept);
    }

    @Override
    public List<DeptNamePto> queryDeptOptions(Integer tenantId, List<Integer> ids) {
        return ids.isEmpty() ? List.of() : Collections.copyToList(lambdaQuery()
                .select(SysDept::getDeptId, SysDept::getDeptName)
                .eq(SysDept::getTenantId, tenantId).in(SysDept::getDeptId, ids).list(), DeptNamePto::fromDept);
    }


    @Override
    public List<SysDeptDiagram> queryDeptParents(Integer tenantId) {
        return deptDiagramMapper.selectList(new LambdaQueryWrapper<SysDeptDiagram>()
                .eq(SysDeptDiagram::getTenantId, tenantId).eq(SysDeptDiagram::getRelationType, "administrative")
                .orderByAsc(SysDeptDiagram::getParentId, SysDeptDiagram::getDeptId));
    }

}
