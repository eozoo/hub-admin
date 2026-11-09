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

import com.cowave.hub.admin.domain.rbac.biz.ScopeBiz;
import com.cowave.hub.admin.domain.sys.entity.bo.OperationChangeBo;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.Set;
import com.cowave.hub.admin.domain.rbac.entity.SysScope;
import com.cowave.hub.admin.domain.rbac.repository.ScopeRepository;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import com.cowave.hub.admin.domain.rbac.entity.SysMenu;
import com.cowave.hub.admin.domain.rbac.entity.SysScopeMenu;
import com.cowave.hub.admin.domain.rbac.repository.MenuRepository;
import com.cowave.zoo.tools.Collections;
import java.util.Objects;
import com.cowave.zoo.framework.access.operation.OperationContext;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class ScopeBizImpl implements ScopeBiz {
    private final ScopeRepository scopeRepository;
    private final MenuRepository menuRepository;

    @Override
    public void create(SysScope scope, List<Integer> menuIds) {
        validContent(scope.getScopeContent());
        validMenus(scope.getTenantId(), menuIds);
        scopeRepository.save(scope);
        scopeRepository.saveMenus(Collections.copyToList(menuIds, id -> SysScopeMenu.fromScope(scope, id)));
    }

    @Override
    public void delete(Integer tenantId, List<Integer> scopeIds) {
        // 保留授权中的范围id，规则删除后按失效处理，不能清空为无限制。
        OperationContext.prepareContent(scopeRepository.queryByIds(tenantId, scopeIds));
        scopeRepository.deleteMenus(tenantId, scopeIds);
        scopeRepository.delete(tenantId, scopeIds);
    }

    @Override
    public void update(SysScope scope, List<Integer> menuIds) {
        SysScope preScope = scopeRepository.queryById(scope.getTenantId(), scope.getScopeId());
        if (preScope == null) {
            return;
        }
        validMenus(scope.getTenantId(), menuIds);
        List<Integer> preMenuIds = scopeRepository.queryMenuIds(scope.getTenantId(), scope.getScopeId());
        Set<Integer> relatedIds = new HashSet<>(preMenuIds);
        relatedIds.addAll(menuIds);
        Map<String, String> menuNames = new HashMap<>();
        menuRepository.queryByIds(scope.getTenantId(), List.copyOf(relatedIds)).forEach(
                menu -> menuNames.put(String.valueOf(menu.getMenuId()), menu.getMenuName()));
        Map<String, Object> before = new LinkedHashMap<>();
        before.put("scopeName", preScope.getScopeName());
        before.put("remark", preScope.getRemark());
        before.put("menuIds", preMenuIds);
        Map<String, Object> after = new LinkedHashMap<>();
        after.put("scopeName", scope.getScopeName());
        after.put("remark", scope.getRemark());
        after.put("menuIds", menuIds);
        OperationContext.prepareContent(new OperationChangeBo(before, after, Map.of("menuId", menuNames)));
        scopeRepository.deleteMenus(scope.getTenantId(), List.of(scope.getScopeId()));
        scopeRepository.saveMenus(Collections.copyToList(menuIds, id -> SysScopeMenu.fromScope(scope, id)));
        // 适用菜单收窄不能使已有角色授权或令牌快照失效，冲突时整体回滚。
        boolean conflict = scopeRepository.referencesConflict(scope.getTenantId());
        HttpAsserts.isFalse(conflict, BAD_REQUEST, "{admin.scope.menus.referenced}");
        scopeRepository.updateName(scope);
    }

    @Override
    public boolean updateContent(SysScope scope) {
        SysScope preScope = scopeRepository.queryById(scope.getTenantId(), scope.getScopeId());
        if (preScope == null || Objects.equals(preScope.getScopeContent(), scope.getScopeContent())) {
            return false;
        }
        validContent(scope.getScopeContent());
        OperationContext.prepareContent(preScope);
        scopeRepository.updateContent(scope);
        return true;
    }

    private void validContent(Map<String, Object> content) {
        Object range = content.get("scope");
        if (range != null) {
            HttpAsserts.isTrue("personal".equals(range) || "dept".equals(range) || "all".equals(range),
                    BAD_REQUEST, "{admin.scope.content.invalid}");
        }
    }

    private void validMenus(Integer tenantId, List<Integer> menuIds) {
        List<SysMenu> menus = menuRepository.queryByIds(tenantId, menuIds);
        HttpAsserts.equals(menuIds.size(), menus.size(), BAD_REQUEST, "{admin.scope.menu.invalid}");
        HttpAsserts.isTrue(menus.stream().allMatch(menu -> "M".equals(menu.getMenuType()) || "C".equals(menu.getMenuType())),
                BAD_REQUEST, "{admin.scope.menu.invalid}");
    }

}
