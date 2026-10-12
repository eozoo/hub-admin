package com.cowave.hub.admin.domain.auth.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.auth.entity.SysUserToken;
import com.cowave.hub.admin.domain.auth.entity.SysUserTokenMenu;
import com.cowave.hub.admin.domain.auth.repository.facade.SysUserTokenRepositoryFacade;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysUserTokenRepository extends SysUserTokenRepositoryFacade, IService<SysUserToken> {

    /**
     * 创建令牌权限
     */
    void createMenus(Integer tokenId, List<SysUserTokenMenu> menus);

    /**
     * 删除令牌
     */
    boolean delete(Integer tenantId, Integer userId, Integer tokenId);

    /**
     * 删除令牌权限
     */
    void deleteMenus(Integer tenantId, Integer tokenId);
}
