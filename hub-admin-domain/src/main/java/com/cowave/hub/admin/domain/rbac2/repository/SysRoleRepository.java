package com.cowave.hub.admin.domain.rbac2.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.rbac2.entity.SysRole;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysRoleRepositoryFacade;

/**
 * @author shanhuiming
 */
public interface SysRoleRepository extends SysRoleRepositoryFacade, IService<SysRole> {

}
