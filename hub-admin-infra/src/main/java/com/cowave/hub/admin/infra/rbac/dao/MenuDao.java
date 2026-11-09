/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0.txt
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and limitations under the License.
 */
/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.cowave.hub.admin.infra.rbac.dao;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.rbac.entity.SysMenu;
import com.cowave.hub.admin.domain.rbac.entity.SysScope;
import com.cowave.hub.admin.domain.rbac.entity.dto.ApiMenuScopeDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.ApiPermitMenu;
import com.cowave.hub.admin.domain.rbac.entity.dto.PermitScopeDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.TokenUserPermitDto;
import com.cowave.hub.admin.domain.rbac.repository.MenuRepository;
import com.cowave.hub.admin.infra.rbac.mapper.MenuMapper;
import com.cowave.zoo.tools.Collections;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * @author shanhuiming
 */
@Repository
public class MenuDao extends ServiceImpl<MenuMapper, SysMenu> implements MenuRepository {

    @Override
    public List<SysMenu> queryList(Integer tenantId) {
        return lambdaQuery().eq(SysMenu::getTenantId, tenantId)
                .orderByAsc(SysMenu::getMenuOrder, SysMenu::getMenuId).list();
    }

    @Override
    public SysMenu queryById(Integer tenantId, Integer menuId) {
        return lambdaQuery().eq(SysMenu::getTenantId, tenantId).eq(SysMenu::getMenuId, menuId).one();
    }

    @Override
    public void deleteMenus(Integer tenantId, List<Integer> menuIds) {
        lambdaUpdate().eq(SysMenu::getTenantId, tenantId).in(SysMenu::getMenuId, menuIds).remove();
    }

    @Override
    public void updateMenu(SysMenu menu) {
        lambdaUpdate().eq(SysMenu::getTenantId, menu.getTenantId()).eq(SysMenu::getMenuId, menu.getMenuId())
                .set(SysMenu::getParentId, menu.getParentId())
                .set(SysMenu::getMenuName, menu.getMenuName())
                .set(SysMenu::getMenuType, menu.getMenuType())
                .set(SysMenu::getMenuOrder, menu.getMenuOrder())
                .set(SysMenu::getMenuPermit, menu.getMenuPermit())
                .set(SysMenu::getMenuPath, menu.getMenuPath())
                .set(SysMenu::getMenuParam, menu.getMenuParam())
                .set(SysMenu::getMenuIcon, menu.getMenuIcon())
                .set(SysMenu::getComponent, menu.getComponent())
                .set(SysMenu::getIsFrame, menu.getIsFrame())
                .set(SysMenu::getIsCache, menu.getIsCache())
                .set(SysMenu::getIsVisible, menu.getIsVisible())
                .set(SysMenu::getIsProtected, menu.getIsProtected())
                .set(SysMenu::getIsTemplate, menu.getIsTemplate())
                .set(SysMenu::getRemark, menu.getRemark())
                .set(SysMenu::getUpdateBy, menu.getUpdateBy())
                .set(SysMenu::getUpdateTime, menu.getUpdateTime())
                .update();
    }

    @Override
    public void updateStatus(SysMenu menu) {
        lambdaUpdate().eq(SysMenu::getTenantId, menu.getTenantId()).eq(SysMenu::getMenuId, menu.getMenuId())
                .set(SysMenu::getMenuStatus, menu.getMenuStatus())
                .set(SysMenu::getUpdateBy, menu.getUpdateBy())
                .set(SysMenu::getUpdateTime, menu.getUpdateTime()).update();
    }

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

        List<Integer> menuIds = Collections.copyToList(menus, ApiPermitMenu::getMenuId);
        List<ApiMenuScopeDto> menuScopes = admin
                ? baseMapper.selectApiScopes(tenantId, menuIds)
                : baseMapper.selectApiScopesByUser(tenantId, userId, menuIds);
        Map<Integer, List<SysScope>> scopesByMenu = Collections.groupToMap(menuScopes,
                ApiMenuScopeDto::getMenuId, scope -> (SysScope) scope);
        for (ApiPermitMenu menu : menus) {
            menu.setScopes(scopesByMenu.getOrDefault(menu.getMenuId(), List.of()));
        }
        return menus;
    }

    @Override
    public List<PermitScopeDto> queryPermitScopes(Integer tenantId, Integer userId) {
        return baseMapper.selectPermitScopes(tenantId, userId);
    }

    @Override
    public List<SysMenu> queryByIds(Integer tenantId, List<Integer> ids) {
        return ids.isEmpty() ? List.of() : lambdaQuery().eq(SysMenu::getTenantId, tenantId)
                .in(SysMenu::getMenuId, ids).list();
    }

    @Override
    public List<TokenUserPermitDto> queryTokenUserPermits(Integer tenantId, List<Integer> userIds) {
        return userIds.isEmpty() ? List.of() : baseMapper.queryTokenUserPermits(tenantId, userIds);
    }
}
