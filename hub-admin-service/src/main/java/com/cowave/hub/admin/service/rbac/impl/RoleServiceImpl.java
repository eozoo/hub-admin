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
import com.cowave.hub.admin.domain.rbac.biz.RoleBiz;
import com.cowave.hub.admin.domain.rbac.entity.SysMenu;
import com.cowave.hub.admin.domain.rbac.entity.SysRole;
import com.cowave.hub.admin.domain.rbac.entity.SysRoleMenu;
import com.cowave.hub.admin.domain.rbac.entity.SysScope;
import com.cowave.hub.admin.domain.rbac.entity.SysScopeMenu;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleCreate;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleMenuUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleStatusUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleTemplateUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleUserUpdate;
import com.cowave.hub.admin.domain.rbac.entity.dto.RoleNameDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.RoleUserDto;
import com.cowave.hub.admin.domain.rbac.entity.query.RoleQuery;
import com.cowave.hub.admin.domain.rbac.entity.query.RoleUserQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.RoleExportVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.RoleInfoVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.RoleMenuVo;
import com.cowave.hub.admin.domain.rbac.repository.facade.MenuRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.repository.facade.RoleRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.repository.facade.ScopeRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.repository.facade.UserRepositoryFacade;
import com.cowave.hub.admin.service.rbac.RoleService;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {
    private final UserTokenBiz tokenPermissionBiz;
    private final RoleBiz roleBiz;
    private final RoleRepositoryFacade roleRepositoryFacade;
    private final MenuRepositoryFacade menuRepositoryFacade;
    private final ScopeRepositoryFacade scopeRepositoryFacade;
    private final UserRepositoryFacade userRepositoryFacade;

    @Override
    public Page<SysRole> list(RoleQuery query, long pageIndex, long pageSize) {
        return roleRepositoryFacade.queryList(Access.tenantId(), query, pageIndex, pageSize);
    }

    @Override
    public RoleInfoVo info(Integer roleId) {
        Integer tenantId = Access.tenantId();
        SysRole role = roleRepositoryFacade.queryById(tenantId, roleId);
        return role == null ? null : RoleInfoVo.fromRole(role, roleRepositoryFacade.queryMenus(tenantId, roleId));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(RoleCreate roleCreate) {
        SysRole role = roleCreate.newRole();
        role.setTenantId(Access.tenantId());
        roleBiz.add(role);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Integer> roleIds) {
        roleBiz.delete(Access.tenantId(), roleIds);
        tokenPermissionBiz.markAffectedTokens(Access.tenantId(), List.of());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(RoleUpdate roleUpdate) {
        SysRole role = roleUpdate.newRole();
        role.setTenantId(Access.tenantId());
        role.setUpdateBy(Access.userAccount());
        role.setUpdateTime(Access.accessTime());
        roleBiz.update(role);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateStatus(RoleStatusUpdate statusUpdate) {
        SysRole role = new SysRole();
        role.setTenantId(Access.tenantId());
        role.setRoleId(statusUpdate.getRoleId());
        role.setRoleStatus(statusUpdate.getRoleStatus());
        role.setUpdateBy(Access.userAccount());
        role.setUpdateTime(Access.accessTime());
        roleBiz.updateStatus(role);
        tokenPermissionBiz.markAffectedTokens(role.getTenantId(), List.of());
    }

    @Override
    public List<RoleMenuVo> menuOptions(Integer roleId) {
        Integer tenantId = Access.tenantId();
        if (roleRepositoryFacade.queryById(tenantId, roleId) == null) {
            return List.of();
        }
        Map<Integer, Integer> selected = new HashMap<>();
        for (SysRoleMenu relation : roleRepositoryFacade.queryMenus(tenantId, roleId)) {
            selected.put(relation.getMenuId(), relation.getScopeId());
        }
        List<SysScope> scopes = scopeRepositoryFacade.queryOptions(tenantId);
        Map<Integer, SysScope> scopeMap = new HashMap<>();
        for (SysScope scope : scopes) {
            scopeMap.put(scope.getScopeId(), scope);
        }
        Map<Integer, List<Integer>> matched = new HashMap<>();
        for (SysScopeMenu relation : scopeRepositoryFacade.queryMatchedMenus(tenantId)) {
            matched.computeIfAbsent(relation.getMenuId(), key -> new ArrayList<>()).add(relation.getScopeId());
        }
        Map<Integer, RoleMenuVo> nodes = new LinkedHashMap<>();
        for (SysMenu menu : menuRepositoryFacade.queryList(tenantId)) {
            RoleMenuVo node = RoleMenuVo.fromMenu(menu);
            node.setChecked(selected.containsKey(menu.getMenuId()));
            Integer scopeId = selected.get(menu.getMenuId());
            node.setScopeId(scopeId);
            for (SysScope scope : scopes) {
                if (menu.getMenuPermit() != null && !menu.getMenuPermit().isBlank()
                        && matched.getOrDefault(menu.getMenuId(), List.of()).contains(scope.getScopeId())) {
                    node.getScopes().add(RoleMenuVo.ScopeOption.fromScope(scope));
                }
            }
            // 不可再新选的原范围仍回填，规则删除后也不把原授权误显示为全部数据。
            if (scopeId != null && node.getScopes().stream().noneMatch(option -> scopeId.equals(option.getScopeId()))) {
                SysScope scope = scopeMap.get(scopeId);
                RoleMenuVo.ScopeOption option = scope == null ? new RoleMenuVo.ScopeOption()
                        : RoleMenuVo.ScopeOption.fromScope(scope);
                option.setScopeId(scopeId);
                option.setDisabled(true);
                node.getScopes().add(option);
            }
            nodes.put(menu.getMenuId(), node);
        }
        List<RoleMenuVo> roots = new ArrayList<>();
        for (RoleMenuVo node : nodes.values()) {
            RoleMenuVo parent = nodes.get(node.getParentId());
            if (parent == null) {
                roots.add(node);
            } else {
                parent.getChildren().add(node);
            }
        }
        return roots;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateMenus(RoleMenuUpdate roleUpdate) {
        Integer tenantId = Access.tenantId();
        List<SysRoleMenu> menus = Collections.copyToList(roleUpdate.getMenuScopes(),
                menu -> menu.newRoleMenu(tenantId, roleUpdate.getRoleId()));
        roleBiz.updateMenus(tenantId, roleUpdate.getRoleId(), menus);
        tokenPermissionBiz.markAffectedTokens(tenantId, List.of());
    }

    @Override
    public List<RoleExportVo> export(RoleQuery query) {
        return Collections.copyToList(roleRepositoryFacade.queryList(Access.tenantId(), query), RoleExportVo::fromRole);
    }

    @Override
    public List<SysRole> templateOptions() {
        Integer tenantId = Access.tenantId();
        HttpAsserts.equals(1, tenantId,
                BAD_REQUEST, "{admin.role.template.system}");
        return roleRepositoryFacade.queryList(tenantId, new RoleQuery());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateTemplates(RoleTemplateUpdate templateUpdate) {
        roleBiz.updateTemplates(Access.tenantId(), List.copyOf(templateUpdate.getRoleIds()),
                Access.userAccount(), Access.accessTime());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void grantUser(RoleUserUpdate roleUpdate) {
        SysRole role = roleRepositoryFacade.queryById(Access.tenantId(), roleUpdate.getRoleId());
        if (role != null) {
            roleBiz.grantMembers(role, List.copyOf(roleUpdate.getUserIds()), Access.userAccount(), Access.accessTime());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void cancelUser(RoleUserUpdate roleUpdate) {
        SysRole role = roleRepositoryFacade.queryById(Access.tenantId(), roleUpdate.getRoleId());
        if (role != null) {
            roleBiz.removeMembers(role, List.copyOf(roleUpdate.getUserIds()));
            tokenPermissionBiz.markAffectedTokens(role.getTenantId(), List.copyOf(roleUpdate.getUserIds()));
        }
    }

    @Override
    public Page<RoleUserDto> getAuthedUser(RoleUserQuery query, long pageIndex, long pageSize) {
        return userRepositoryFacade.queryRoleMembers(Access.tenantId(), query, true, pageIndex, pageSize);
    }

    @Override
    public Page<RoleUserDto> getUnAuthedUser(RoleUserQuery query, long pageIndex, long pageSize) {
        return userRepositoryFacade.queryRoleMembers(Access.tenantId(), query, false, pageIndex, pageSize);
    }

    @Override
    public List<String> getNames(List<Integer> roleIds) {
        Map<Integer, String> names = new HashMap<>();
        for (RoleNameDto role : roleRepositoryFacade.queryRoleOptions(Access.tenantId(), roleIds)) {
            names.put(role.getRoleId(), role.getRoleName());
        }
        return Collections.copyToList(roleIds, names::get);
    }

    @Override
    public List<RoleNameDto> roleOptions() {
        return roleRepositoryFacade.queryRoleOptions(Access.tenantId());
    }
}
