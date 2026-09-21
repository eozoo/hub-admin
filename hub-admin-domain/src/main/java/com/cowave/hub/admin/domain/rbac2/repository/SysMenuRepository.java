package com.cowave.hub.admin.domain.rbac2.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.rbac2.entity.SysMenu;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysMenuRepositoryFacade;

/**
 * @author shanhuiming
 */
public interface SysMenuRepository extends SysMenuRepositoryFacade, IService<SysMenu> {

}
