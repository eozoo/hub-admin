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
package com.cowave.hub.admin.domain.rbac.biz.impl;

import com.cowave.hub.admin.domain.rbac.biz.MenuBiz;
import com.cowave.hub.admin.domain.rbac.entity.SysMenu;
import com.cowave.hub.admin.domain.rbac.repository.MenuRepository;
import com.cowave.hub.admin.domain.rbac.repository.RoleRepository;
import com.cowave.hub.admin.domain.rbac.repository.ScopeRepository;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import com.cowave.zoo.framework.access.operation.OperationContext;
import com.cowave.zoo.tools.Collections;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class MenuBizImpl implements MenuBiz {
    private final MenuRepository menuRepository;
    private final RoleRepository roleRepository;
    private final ScopeRepository scopeRepository;

    @Override
    public void add(SysMenu menu) {
        validMenu(menu);
        menuRepository.save(menu);
    }

    @Override
    public void delete(Integer tenantId, Integer menuId) {
        List<SysMenu> menus = menuRepository.queryList(tenantId);
        if (menus.stream().noneMatch(menu -> menuId.equals(menu.getMenuId()))) {
            return;
        }
        // 仅收集当前租户的子树，再先清理授权关联，避免留下失效菜单授权。
        Set<Integer> ids = new LinkedHashSet<>();
        ids.add(menuId);
        boolean expanded;
        do {
            expanded = false;
            for (SysMenu menu : menus) {
                if (ids.contains(menu.getParentId()) && ids.add(menu.getMenuId())) {
                    expanded = true;
                }
            }
        } while (expanded);
        List<Integer> menuIds = new ArrayList<>(ids);
        OperationContext.prepareContent(Collections.filterCopyToList(menus,
                menu -> menu, menu -> ids.contains(menu.getMenuId())));
        roleRepository.deleteMenusByMenuIds(tenantId, menuIds);
        menuRepository.deleteMenus(tenantId, menuIds);
        boolean conflict = scopeRepository.referencesConflict(tenantId);
        HttpAsserts.isFalse(conflict, BAD_REQUEST, "{admin.scope.menus.referenced}");
        scopeRepository.deleteMenusByMenuIds(tenantId, menuIds);
    }

    @Override
    public void update(SysMenu menu) {
        SysMenu preMenu = menuRepository.queryById(menu.getTenantId(), menu.getMenuId());
        if (preMenu == null) {
            return;
        }
        validMenu(menu);
        OperationContext.prepareContent(preMenu);
        menuRepository.updateMenu(menu);
        if (!Objects.equals(preMenu.getParentId(), menu.getParentId())
                || !Objects.equals(preMenu.getMenuType(), menu.getMenuType())
                || !Objects.equals(preMenu.getMenuPermit(), menu.getMenuPermit())) {
            boolean conflict = scopeRepository.referencesConflict(menu.getTenantId());
            HttpAsserts.isFalse(conflict, BAD_REQUEST, "{admin.scope.menus.referenced}");
        }
    }

    @Override
    public void updateStatus(SysMenu menu) {
        SysMenu preMenu = menuRepository.queryById(menu.getTenantId(), menu.getMenuId());
        if (preMenu == null) {
            return;
        }
        OperationContext.prepareContent(preMenu);
        menuRepository.updateStatus(menu);
    }

    private void validMenu(SysMenu menu) {
        HttpAsserts.isTrue(Objects.equals(menu.getTenantId(), 1) || menu.getIsTemplate() == 0,
                BAD_REQUEST, "{admin.menu.template.system}");
        if (!"B".equals(menu.getMenuType())) {
            HttpAsserts.notBlank(menu.getMenuPath(), BAD_REQUEST, "{admin.menu.path.null}");
        }
        List<SysMenu> menus = menuRepository.queryList(menu.getTenantId());
        Map<Integer, SysMenu> menuMap = new HashMap<>();
        for (SysMenu item : menus) {
            menuMap.put(item.getMenuId(), item);
        }

        // 目录只能挂在目录下，菜单挂在目录下，按钮挂在页面菜单下。
        if (menu.getParentId() == 0) {
            HttpAsserts.isFalse("B".equals(menu.getMenuType()), BAD_REQUEST, "{admin.menu.parent.invalid}");
        } else {
            SysMenu parent = menuMap.get(menu.getParentId());
            HttpAsserts.notNull(parent, BAD_REQUEST, "{admin.menu.parent.invalid}");
            String parentType = "B".equals(menu.getMenuType()) ? "C" : "M";
            HttpAsserts.equals(parentType, parent.getMenuType(), BAD_REQUEST, "{admin.menu.parent.invalid}");
        }

        // 修改父节点不能形成循环；修改节点类型不能使已有子节点失去合法父级。
        Set<Integer> visited = new HashSet<>();
        Integer parentId = menu.getParentId();
        while (parentId != null && parentId != 0) {
            HttpAsserts.isTrue(visited.add(parentId) && !parentId.equals(menu.getMenuId()),
                    BAD_REQUEST, "{admin.menu.parent.cycle}");
            SysMenu parent = menuMap.get(parentId);
            parentId = parent == null ? null : parent.getParentId();
        }
        for (SysMenu child : menus) {
            if (Objects.equals(child.getParentId(), menu.getMenuId())) {
                String parentType = "B".equals(child.getMenuType()) ? "C" : "M";
                HttpAsserts.equals(parentType, menu.getMenuType(), BAD_REQUEST, "{admin.menu.children.invalid}");
            }
        }
    }
}
