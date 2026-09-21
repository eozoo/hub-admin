package com.cowave.hub.admin.domain.rbac2.repository.facade;

import com.cowave.hub.admin.domain.rbac2.entity.pto.UserDeptPto;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysDeptRepositoryFacade {

    /**
     * 查询用户部门及关联岗位 ID
     */
    List<UserDeptPto> queryUserDepts(Integer tenantId, Integer userId);
}
