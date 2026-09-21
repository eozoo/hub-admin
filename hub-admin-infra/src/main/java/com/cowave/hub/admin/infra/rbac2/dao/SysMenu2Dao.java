/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.cowave.hub.admin.infra.rbac2.dao;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.rbac2.entity.SysMenu;
import com.cowave.hub.admin.domain.rbac2.entity.SysScope;
import com.cowave.hub.admin.domain.rbac2.entity.pto.ApiMenuScopePto;
import com.cowave.hub.admin.domain.rbac2.entity.pto.ApiPermitMenu;
import com.cowave.hub.admin.domain.rbac2.entity.pto.PermitScopePto;
import com.cowave.hub.admin.domain.rbac2.repository.SysMenuRepository;
import com.cowave.hub.admin.infra.rbac2.mapper.SysMenu2Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author shanhuiming
 */
@Repository
public class SysMenu2Dao extends ServiceImpl<SysMenu2Mapper, SysMenu> implements SysMenuRepository {

    @Override
    public List<SysMenu> queryMenusByAdmin(Integer tenantId) {
        return baseMapper.selectMenusByAdmin(tenantId);
    }

    @Override
    public List<SysMenu> queryMenusByUser(Integer tenantId, Integer userId) {
        return baseMapper.selectMenusByUser(tenantId, userId);
    }

    @Override
    public List<ApiPermitMenu> queryApiPermits(Integer tenantId, Integer userId, boolean admin) {
        List<ApiPermitMenu> menus = admin
                ? baseMapper.selectApiPermitsByAdmin(tenantId)
                : baseMapper.selectApiPermitsByUser(tenantId, userId);
        if (menus.isEmpty()) {
            return menus;
        }

        List<Integer> menuIds = menus.stream().map(ApiPermitMenu::getMenuId).toList();
        List<ApiMenuScopePto> menuScopes = admin
                ? baseMapper.selectApiScopes(tenantId, menuIds)
                : baseMapper.selectApiScopesByUser(tenantId, userId, menuIds);
        Map<Integer, List<SysScope>> scopesByMenu = menuScopes.stream().collect(Collectors.groupingBy(
                ApiMenuScopePto::getMenuId, Collectors.mapping(scope -> (SysScope) scope, Collectors.toList())));
        for (ApiPermitMenu menu : menus) {
            menu.setScopes(scopesByMenu.getOrDefault(menu.getMenuId(), List.of()));
        }
        return menus;
    }

    @Override
    public List<PermitScopePto> queryPermitScopes(Integer tenantId, Integer userId) {
        return baseMapper.selectPermitScopes(tenantId, userId);
    }

}
