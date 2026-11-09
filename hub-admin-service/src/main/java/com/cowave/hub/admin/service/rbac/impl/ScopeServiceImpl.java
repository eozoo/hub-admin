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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.auth.biz.UserTokenBiz;
import com.cowave.hub.admin.domain.auth.entity.dto.ScopeTokenDto;
import com.cowave.hub.admin.domain.auth.repository.facade.UserTokenRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.biz.RoleBiz;
import com.cowave.hub.admin.domain.rbac.biz.ScopeBiz;
import com.cowave.hub.admin.domain.rbac.entity.SysScope;
import com.cowave.hub.admin.domain.rbac.entity.vo.ScopeVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.MenuVo;
import com.cowave.hub.admin.domain.rbac.entity.SysMenu;
import com.cowave.hub.admin.domain.rbac.entity.vo.ScopeRoleVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.ScopeTokenVo;
import com.cowave.hub.admin.domain.rbac.repository.facade.MenuRepositoryFacade;
import com.cowave.zoo.tools.Collections;
import com.cowave.hub.admin.domain.rbac.entity.command.ScopeCreate;
import com.cowave.hub.admin.domain.rbac.entity.command.ScopeInfoUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.ScopeNameUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.ScopeReferenceCancel;
import com.cowave.hub.admin.domain.rbac.entity.dto.ScopeRoleDto;
import com.cowave.hub.admin.domain.rbac.entity.query.ScopeQuery;
import com.cowave.hub.admin.domain.rbac.repository.facade.RoleRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.repository.facade.ScopeRepositoryFacade;
import com.cowave.hub.admin.service.rbac.ScopeService;
import com.cowave.zoo.framework.access.Access;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.LinkedHashMap;
import java.util.ArrayList;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class ScopeServiceImpl implements ScopeService {
    private final ScopeBiz scopeBiz;
    private final UserTokenBiz tokenBiz;
    private final RoleBiz roleBiz;
    private final RoleRepositoryFacade roleRepositoryFacade;
    private final UserTokenRepositoryFacade tokenRepositoryFacade;
    private final ScopeRepositoryFacade scopeRepositoryFacade;
    private final MenuRepositoryFacade menuRepositoryFacade;

    @Override
    public Page<SysScope> list(ScopeQuery query, long pageIndex, long pageSize) {
        return scopeRepositoryFacade.queryList(Access.tenantId(), query, pageIndex, pageSize);
    }

    @Override
    public ScopeVo info(Integer scopeId) {
        Integer tenantId = Access.tenantId();
        SysScope scope = scopeRepositoryFacade.queryById(tenantId, scopeId);
        return scope == null ? null : ScopeVo.fromScope(scope, scopeRepositoryFacade.queryMenuIds(tenantId, scopeId));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void create(ScopeCreate scopeCreate) {
        SysScope scope = scopeCreate.newScope();
        scope.setTenantId(Access.tenantId());
        scopeBiz.create(scope, List.copyOf(scopeCreate.getMenuIds()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Integer> scopeIds) {
        tokenBiz.markScopeChanged(Access.tenantId(), scopeIds);
        scopeBiz.delete(Access.tenantId(), scopeIds);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(ScopeNameUpdate nameUpdate) {
        SysScope scope = nameUpdate.newScope();
        scope.setTenantId(Access.tenantId());
        scope.setUpdateBy(Access.userAccount());
        scope.setUpdateTime(Access.accessTime());
        scopeBiz.update(scope, List.copyOf(nameUpdate.getMenuIds()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateContent(ScopeInfoUpdate infoUpdate) {
        SysScope scope = infoUpdate.newScope();
        scope.setTenantId(Access.tenantId());
        scope.setUpdateBy(Access.userAccount());
        scope.setUpdateTime(Access.accessTime());
        boolean changed = scopeBiz.updateContent(scope);
        if (changed) {
            tokenBiz.markScopeChanged(scope.getTenantId(), List.of(scope.getScopeId()));
        }
    }

    @Override
    public List<ScopeRoleVo> roleReferences(Integer scopeId) {
        Integer tenantId = Access.tenantId();
        List<ScopeRoleDto> references = roleRepositoryFacade.queryScopeReferences(tenantId, scopeId);
        if (references.isEmpty()) {
            return List.of();
        }
        Map<Integer, SysMenu> menus = Collections.copyToMap(menuRepositoryFacade.queryList(tenantId), SysMenu::getMenuId);
        return Collections.copyToList(references,
                reference -> ScopeRoleVo.fromReference(reference, permissionPath(menus.get(reference.getMenuId()), menus)));
    }

    @Override
    public List<ScopeTokenVo> tokenReferences(Integer scopeId) {
        Integer tenantId = Access.tenantId();
        List<ScopeTokenDto> references = tokenRepositoryFacade.queryScopeReferences(tenantId, scopeId);
        if (references.isEmpty()) {
            return List.of();
        }
        List<SysMenu> menuList = menuRepositoryFacade.queryList(tenantId);
        Map<Integer, SysMenu> menus = Collections.copyToMap(menuList, SysMenu::getMenuId);
        Map<String, SysMenu> permitMenus = new HashMap<>();
        // 令牌快照只保存许可编码，按当前菜单补全路径；同编码取首个匹配节点。
        for (SysMenu menu : menuList) {
            if (menu.getMenuPermit() != null) {
                permitMenus.putIfAbsent(menu.getMenuPermit(), menu);
            }
        }
        return Collections.copyToList(references,
                reference -> ScopeTokenVo.fromReference(reference, permissionPath(permitMenus.get(reference.getPermit()), menus)));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void cancelRoleReferences(ScopeReferenceCancel referenceCancel) {
        roleBiz.cancelScopeReferences(Access.tenantId(), referenceCancel);
        tokenBiz.markAffectedTokens(Access.tenantId(), List.of());
    }

    @Override
    public List<MenuVo> menuOptions() {
        Map<Integer, MenuVo> nodes = new LinkedHashMap<>();
        for (SysMenu menu : menuRepositoryFacade.queryList(Access.tenantId())) {
            if ("M".equals(menu.getMenuType()) || "C".equals(menu.getMenuType())) {
                nodes.put(menu.getMenuId(), MenuVo.fromMenu(menu));
            }
        }
        List<MenuVo> roots = new ArrayList<>();
        for (MenuVo node : nodes.values()) {
            MenuVo parent = nodes.get(node.getParentId());
            if (parent == null) {
                roots.add(node);
            } else {
                parent.getChildren().add(node);
            }
        }
        return roots;
    }

    private List<String> permissionPath(SysMenu menu, Map<Integer, SysMenu> menus) {
        LinkedList<String> names = new LinkedList<>();
        while (menu != null) {
            names.addFirst(menu.getMenuName());
            menu = menus.get(menu.getParentId());
        }
        return names;
    }
}
