package com.cowave.hub.admin.domain.rbac2.repository.facade;

import com.cowave.hub.admin.domain.rbac2.entity.pto.RoleNamePto;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysRoleRepositoryFacade {

    /**
     * 查询租户管理员角色
     */
    Integer queryManagerRoleId(Integer tenantId);

    /**
     * 查询租户访客角色
     */
    Integer queryVisitorRoleId(Integer tenantId);

    /**
     * 查询用户角色编码
     */
    List<String> queryRoleCodes(Integer tenantId, Integer userId);

    /**
     * 查询用户角色名称
     */
    List<String> queryRoleNames(Integer tenantId, Integer userId);

    /**
     * 查询可选角色
     */
    List<RoleNamePto> queryRoleOptions(Integer tenantId);


    /**
     * 按id查询名称
     */
    List<RoleNamePto> queryRoleOptions(Integer tenantId, List<Integer> ids);

}
