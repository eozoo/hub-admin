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

import com.cowave.hub.admin.domain.rbac.biz.RoleBiz;
import com.cowave.hub.admin.domain.sys.entity.bo.OperationChangeBo;
import com.cowave.hub.admin.domain.rbac.entity.SysScope;
import com.cowave.hub.admin.domain.rbac.entity.query.RoleQuery;
import com.cowave.hub.admin.domain.rbac.entity.SysMenu;
import com.cowave.hub.admin.domain.rbac.entity.SysRole;
import com.cowave.hub.admin.domain.rbac.entity.SysRoleMenu;
import com.cowave.hub.admin.domain.rbac.entity.SysScopeMenu;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.entity.command.ScopeReferenceCancel;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac.repository.MenuRepository;
import com.cowave.hub.admin.domain.rbac.repository.RoleRepository;
import com.cowave.hub.admin.domain.rbac.repository.ScopeRepository;
import com.cowave.hub.admin.domain.rbac.repository.UserRepository;
import com.cowave.zoo.framework.access.operation.OperationContext;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class RoleBizImpl implements RoleBiz {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final MenuRepository menuRepository;
    private final ScopeRepository scopeRepository;

    @Override
    public void add(SysRole role) {
        HttpAsserts.isFalse(role.isBuiltin(), BAD_REQUEST, "{admin.role.builtin}");
        HttpAsserts.isFalse(roleRepository.codeConflict(role.getTenantId(), role.getRoleCode(), null),
                BAD_REQUEST, "{admin.role.code.conflict}", role.getRoleCode());
        roleRepository.save(role);
    }

    @Override
    public void delete(Integer tenantId, List<Integer> roleIds) {
        List<SysRole> roles = roleRepository.queryByIds(tenantId, roleIds);
        if (roles.isEmpty()) {
            return;
        }
        HttpAsserts.isFalse(roles.stream().anyMatch(SysRole::isBuiltin), BAD_REQUEST, "{admin.role.builtin}");
        OperationContext.prepareContent(roles);
        List<Integer> ids = Collections.copyToList(roles, SysRole::getRoleId);
        userRepository.deleteRoleMembers(tenantId, ids);
        roleRepository.deleteMenus(tenantId, ids);
        roleRepository.deleteAppMenus(tenantId, ids);
        roleRepository.deleteApps(tenantId, ids);
        roleRepository.deleteRoles(tenantId, ids);
    }

    @Override
    public void update(SysRole role) {
        SysRole preRole = roleRepository.queryById(role.getTenantId(), role.getRoleId());
        if (preRole == null) {
            return;
        }
        // 管理员权限由固定角色编码识别，访客角色由公共成员流程持续使用。
        HttpAsserts.isFalse(preRole.isAdministrator(), BAD_REQUEST, "{admin.role.builtin}");
        if (!Objects.equals(preRole.getRoleCode(), role.getRoleCode())) {
            HttpAsserts.isFalse(preRole.isBuiltin() || role.isBuiltin(), BAD_REQUEST, "{admin.role.builtin}");
            HttpAsserts.isFalse(roleRepository.codeConflict(role.getTenantId(), role.getRoleCode(), role.getRoleId()),
                    BAD_REQUEST, "{admin.role.code.conflict}", role.getRoleCode());
        }
        OperationContext.prepareContent(preRole);
        roleRepository.updateRole(role);
    }

    @Override
    public void updateStatus(SysRole role) {
        SysRole preRole = roleRepository.queryById(role.getTenantId(), role.getRoleId());
        if (preRole == null) {
            return;
        }
        HttpAsserts.isFalse(preRole.isBuiltin(), BAD_REQUEST, "{admin.role.builtin}");
        OperationContext.prepareContent(preRole);
        roleRepository.updateStatus(role);
    }

    @Override
    public void updateMenus(Integer tenantId, Integer roleId, List<SysRoleMenu> menus) {
        SysRole preRole = roleRepository.queryById(tenantId, roleId);
        if (preRole == null) {
            return;
        }
        HttpAsserts.isFalse(preRole.isAdministrator(), BAD_REQUEST, "{admin.role.builtin}");
        Map<Integer, Integer> preScopes = new HashMap<>();
        List<SysRoleMenu> preMenus = roleRepository.queryMenus(tenantId, roleId);
        for (SysRoleMenu menu : preMenus) {
            preScopes.put(menu.getMenuId(), menu.getScopeId());
        }
        List<Integer> menuIds = Collections.copyToList(menus, SysRoleMenu::getMenuId);
        Set<Integer> uniqueIds = new HashSet<>(menuIds);
        HttpAsserts.equals(menuIds.size(), uniqueIds.size(), BAD_REQUEST, "{admin.role.menu.duplicate}");
        Map<Integer, SysMenu> menuMap = new HashMap<>();
        for (SysMenu menu : menuRepository.queryByIds(tenantId, menuIds)) {
            menuMap.put(menu.getMenuId(), menu);
        }
        HttpAsserts.equals(menuIds.size(), menuMap.size(), BAD_REQUEST, "{admin.role.menu.invalid}");

        // 原范围保持原样，包括已删除的规则，避免保存时放大成无限制。
        Set<Integer> newScopeIds = new HashSet<>();
        for (SysRoleMenu menu : menus) {
            if (menu.getScopeId() != null && !Objects.equals(preScopes.get(menu.getMenuId()), menu.getScopeId())) {
                newScopeIds.add(menu.getScopeId());
            }
        }
        Map<Integer, Set<Integer>> matched = new HashMap<>();
        if (!newScopeIds.isEmpty()) {
            for (SysScopeMenu relation : scopeRepository.queryMatchedMenus(tenantId)) {
                matched.computeIfAbsent(relation.getMenuId(), key -> new HashSet<>()).add(relation.getScopeId());
            }
        }
        for (SysRoleMenu menu : menus) {
            if (menu.getScopeId() != null && !Objects.equals(preScopes.get(menu.getMenuId()), menu.getScopeId())) {
                HttpAsserts.isTrue(menuMap.get(menu.getMenuId()).getMenuPermit() != null
                                && !menuMap.get(menu.getMenuId()).getMenuPermit().isBlank()
                                && matched.getOrDefault(menu.getMenuId(), Set.of()).contains(menu.getScopeId()),
                        BAD_REQUEST, "{admin.role.scope.invalid}");
            }
        }
        // 同时保存原授权和本次设置，名称按操作时点记录，后续删改菜单不影响日志解释。
        Set<Integer> relatedMenuIds = new HashSet<>(preScopes.keySet());
        relatedMenuIds.addAll(menuIds);
        Map<Integer, SysMenu> namedMenus = new HashMap<>();
        menuRepository.queryList(tenantId).forEach(menu -> namedMenus.put(menu.getMenuId(), menu));
        Map<String, String> menuNames = new HashMap<>();
        for (Integer id : relatedMenuIds) {
            Deque<String> path = new ArrayDeque<>();
            SysMenu menu = namedMenus.get(id);
            while (menu != null) {
                path.addFirst(menu.getMenuName());
                menu = namedMenus.get(menu.getParentId());
            }
            if (!path.isEmpty()) {
                menuNames.put(String.valueOf(id), String.join(" / ", path));
            }
        }
        Set<Integer> scopeIds = new HashSet<>();
        for (SysRoleMenu menu : preMenus) {
            if (menu.getScopeId() != null) {
                scopeIds.add(menu.getScopeId());
            }
        }
        for (SysRoleMenu menu : menus) {
            if (menu.getScopeId() != null) {
                scopeIds.add(menu.getScopeId());
            }
        }
        Map<String, String> scopeNames = new HashMap<>();
        for (SysScope scope : scopeRepository.queryByIds(tenantId, List.copyOf(scopeIds))) {
            scopeNames.put(String.valueOf(scope.getScopeId()), scope.getScopeName());
        }
        OperationContext.prepareContent(new OperationChangeBo(
                Map.of("roleName", preRole.getRoleName(), "menuScopes", preMenus),
                Map.of("menuScopes", menus), Map.of("menuId", menuNames, "scopeId", scopeNames)));
        // 全部检查通过后替换菜单授权，失败由入口事务回滚。
        roleRepository.deleteMenus(tenantId, List.of(roleId));
        roleRepository.saveMenus(menus);
    }

    @Override
    public void updateTemplates(Integer tenantId, List<Integer> roleIds, String operator, Date operationTime) {
        HttpAsserts.equals(1, tenantId, BAD_REQUEST, "{admin.role.template.system}");
        if (!roleIds.isEmpty()) {
            List<SysRole> roles = roleRepository.queryByIds(tenantId, roleIds);
            HttpAsserts.equals(roleIds.size(), roles.size(), BAD_REQUEST, "{admin.role.template.invalid}");
        }
        List<SysRole> allRoles = roleRepository.queryList(tenantId, new RoleQuery());
        List<Integer> preIds = Collections.filterCopyToList(allRoles, SysRole::getRoleId, role -> role.getIsTemplate() == 1);
        Map<String, String> roleNames = new HashMap<>();
        allRoles.forEach(role -> roleNames.put(String.valueOf(role.getRoleId()), role.getRoleName()));
        OperationContext.prepareContent(new OperationChangeBo(Map.of("roleIds", preIds),
                Map.of("roleIds", roleIds), Map.of("roleId", roleNames)));
        // 只修改标记发生变化的角色；模板变化仅影响后续新建的租户。
        roleRepository.updateTemplates(tenantId, roleIds, 0, operator, operationTime);
        if (!roleIds.isEmpty()) {
            roleRepository.updateTemplates(tenantId, roleIds, 1, operator, operationTime);
        }
    }

    @Override
    public void grantMembers(SysRole role, List<Integer> userIds, String operator, Date operationTime) {
        HttpAsserts.equals(EnableStatus.ENABLE, role.getRoleStatus(),
                BAD_REQUEST, "{admin.role.disabled}");
        long candidates = userRepository.countMemberCandidates(role.getTenantId(), userIds);
        HttpAsserts.equals((long) userIds.size(), candidates, BAD_REQUEST, "{admin.role.members.invalid}");
        Map<String, String> userNames = new HashMap<>();
        userRepository.queryMemberNameOptions(role.getTenantId(), userIds).forEach(
                user -> userNames.put(String.valueOf(user.getUserId()), user.getUserName()));
        OperationContext.prepareContent(new OperationChangeBo(Map.of("roleName", role.getRoleName()),
                Map.of("userIds", userIds), Map.of("userId", userNames)));
        userRepository.grantMemberRoles(role.getTenantId(), role.getRoleId(), userIds, operator, operationTime);
    }

    @Override
    public void removeMembers(SysRole role, List<Integer> userIds) {
        // 公共访客关系由加入公共租户维护，不能通过角色成员入口撤销。
        HttpAsserts.isFalse("visitor".equals(role.getRoleCode()), BAD_REQUEST, "{admin.role.builtin}");
        SysUser systemAdmin = userRepository.queryByAccount("sysAdmin");
        HttpAsserts.isFalse(systemAdmin != null && userIds.contains(systemAdmin.getUserId()),
                BAD_REQUEST, "{admin.role.member.protected}");
        Map<String, String> userNames = new HashMap<>();
        userRepository.queryMemberNameOptions(role.getTenantId(), userIds).forEach(
                user -> userNames.put(String.valueOf(user.getUserId()), user.getUserName()));
        OperationContext.prepareContent(new OperationChangeBo(Map.of("roleName", role.getRoleName()),
                Map.of("userIds", userIds), Map.of("userId", userNames)));
        userRepository.removeMemberRoles(role.getTenantId(), role.getRoleId(), userIds);
    }

    @Override
    public void cancelScopeReferences(Integer tenantId, ScopeReferenceCancel referenceCancel) {
        // 原范围作为更新条件，避免覆盖已由其他入口修改的授权。
        for (ScopeReferenceCancel.Reference reference : referenceCancel.getReferences()) {
            roleRepository.cancelScopeReference(tenantId, referenceCancel.getScopeId(),
                    reference.getRoleId(), reference.getMenuId());
        }
    }
}
