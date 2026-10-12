package com.cowave.hub.admin.domain.rbac2.repository.facade;

import com.cowave.hub.admin.domain.rbac2.entity.SysDeptDiagram;

import com.cowave.hub.admin.domain.rbac2.entity.pto.DeptNamePto;

import com.cowave.hub.admin.domain.rbac2.entity.pto.UserDeptPto;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysDeptRepositoryFacade {

    /**
     * 查询用户部门及岗位
     */
    List<UserDeptPto> queryUserDepts(Integer tenantId, Integer userId);

    /**
     * 查询可选部门
     */
    List<DeptNamePto> queryDeptOptions(Integer tenantId);


    /**
     * 按id查询名称
     */
    List<DeptNamePto> queryDeptOptions(Integer tenantId, List<Integer> ids);


    /**
     * 查询部门行政隶属关系
     */
    List<SysDeptDiagram> queryDeptParents(Integer tenantId);

}
