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
package com.cowave.hub.admin.service.rbac.impl;

import com.cowave.hub.admin.domain.auth.biz.UserTokenBiz;
import com.cowave.hub.admin.domain.rbac.biz.MenuBiz;
import com.cowave.hub.admin.domain.rbac.entity.SysMenu;
import com.cowave.hub.admin.domain.rbac.entity.command.MenuCreate;
import com.cowave.hub.admin.domain.rbac.entity.command.MenuStatusUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.MenuUpdate;
import com.cowave.hub.admin.domain.rbac.entity.query.MenuQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.MenuExportVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.MenuVo;
import com.cowave.hub.admin.domain.rbac.repository.facade.MenuRepositoryFacade;
import com.cowave.hub.admin.service.rbac.MenuService;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements MenuService {
    private final UserTokenBiz tokenPermissionBiz;

    private final MenuBiz menuBiz;
    private final MenuRepositoryFacade menuRepositoryFacade;

    @Override
    public List<MenuVo> tree() {
        return menuTree(menuRepositoryFacade.queryList(Access.tenantId()));
    }

    @Override
    public List<MenuVo> list(MenuQuery query) {
        List<SysMenu> menus = menuRepositoryFacade.queryList(Access.tenantId());
        if (StringUtils.isBlank(query.getMenuName()) && query.getMenuStatus() == null && query.getMenuIds() == null) {
            return menuTree(menus);
        }
        // 命中子节点时保留祖先，筛选结果仍能表达完整层级。
        Map<Integer, SysMenu> menuMap = new HashMap<>();
        for (SysMenu menu : menus) {
            menuMap.put(menu.getMenuId(), menu);
        }
        Set<Integer> ids = new HashSet<>();
        for (SysMenu menu : menus) {
            boolean nameMatched = StringUtils.isBlank(query.getMenuName())
                    || StringUtils.containsIgnoreCase(menu.getMenuName(), query.getMenuName().trim());
            boolean idMatched = query.getMenuIds() == null || query.getMenuIds().contains(menu.getMenuId());
            if (idMatched && nameMatched && (query.getMenuStatus() == null || query.getMenuStatus() == menu.getMenuStatus())) {
                SysMenu parent = menu;
                while (parent != null && ids.add(parent.getMenuId())) {
                    parent = menuMap.get(parent.getParentId());
                }
            }
        }
        return menuTree(menus.stream().filter(menu -> ids.contains(menu.getMenuId())).toList());
    }

    @Override
    public SysMenu info(Integer menuId) {
        return menuRepositoryFacade.queryById(Access.tenantId(), menuId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(MenuCreate menuCreate) {
        SysMenu menu = menuCreate.newMenu();
        menu.setTenantId(Access.tenantId());
        menuBiz.add(menu);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(Integer menuId) {
        menuBiz.delete(Access.tenantId(), menuId);
        tokenPermissionBiz.markAffectedTokens(Access.tenantId(), List.of());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(MenuUpdate menuUpdate) {
        SysMenu menu = menuUpdate.newMenu();
        menu.setTenantId(Access.tenantId());
        // Wrapper 更新不触发实体审计填充。
        menu.setUpdateBy(Access.userAccount());
        menu.setUpdateTime(Access.accessTime());
        menuBiz.update(menu);
        tokenPermissionBiz.markAffectedTokens(menu.getTenantId(), List.of());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateStatus(MenuStatusUpdate statusUpdate) {
        SysMenu menu = new SysMenu();
        menu.setTenantId(Access.tenantId());
        menu.setMenuId(statusUpdate.getMenuId());
        menu.setMenuStatus(statusUpdate.getMenuStatus());
        menu.setUpdateBy(Access.userAccount());
        menu.setUpdateTime(Access.accessTime());
        menuBiz.updateStatus(menu);
        tokenPermissionBiz.markAffectedTokens(menu.getTenantId(), List.of());
    }

    @Override
    public List<MenuExportVo> export(MenuQuery query) {
        List<MenuVo> roots = list(query);
        List<SysMenu> menus = new ArrayList<>();
        Deque<MenuVo> pending = new ArrayDeque<>(roots);
        while (!pending.isEmpty()) {
            MenuVo menu = pending.removeFirst();
            menus.add(menu);
            List<MenuVo> children = menu.getChildren();
            for (int index = children.size() - 1; index >= 0; index--) {
                pending.addFirst(children.get(index));
            }
        }
        return Collections.copyToList(menus, MenuExportVo::fromMenu);
    }

    private List<MenuVo> menuTree(List<SysMenu> menus) {
        Map<Integer, MenuVo> menuMap = new LinkedHashMap<>();
        for (SysMenu menu : menus) {
            menuMap.put(menu.getMenuId(), MenuVo.fromMenu(menu));
        }
        List<MenuVo> roots = new ArrayList<>();
        for (MenuVo menu : menuMap.values()) {
            MenuVo parent = menuMap.get(menu.getParentId());
            if (parent == null) {
                roots.add(menu);
            } else {
                parent.getChildren().add(menu);
            }
        }
        return roots;
    }
}
