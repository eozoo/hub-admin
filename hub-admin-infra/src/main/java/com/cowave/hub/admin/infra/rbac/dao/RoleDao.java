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
package com.cowave.hub.admin.infra.rbac.dao;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.rbac.entity.SysRole;
import com.cowave.hub.admin.domain.rbac.entity.SysRoleApp;
import com.cowave.hub.admin.domain.rbac.entity.SysRoleAppMenu;
import com.cowave.hub.admin.domain.rbac.entity.SysRoleMenu;
import com.cowave.hub.admin.domain.rbac.entity.dto.RoleNameDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.ScopeRoleDto;
import com.cowave.hub.admin.domain.rbac.entity.query.RoleQuery;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac.repository.RoleRepository;
import com.cowave.hub.admin.infra.rbac.mapper.RoleAppMapper;
import com.cowave.hub.admin.infra.rbac.mapper.RoleAppMenuMapper;
import com.cowave.hub.admin.infra.rbac.mapper.RoleMapper;
import com.cowave.hub.admin.infra.rbac.mapper.RoleMenuMapper;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class RoleDao extends ServiceImpl<RoleMapper, SysRole> implements RoleRepository {
    private final RoleMenuMapper roleMenuMapper;
    private final RoleAppMapper roleAppMapper;
    private final RoleAppMenuMapper roleAppMenuMapper;

    @Override
    public Page<SysRole> queryList(Integer tenantId, RoleQuery query, long pageIndex, long pageSize) {
        return lambdaQuery().eq(SysRole::getTenantId, tenantId)
                .eq(query.getRoleStatus() != null, SysRole::getRoleStatus, query.getRoleStatus())
                .and(StringUtils.isNotBlank(query.getKeyword()), conditions -> conditions
                        .like(SysRole::getRoleName, query.getKeyword()).or().like(SysRole::getRoleCode, query.getKeyword()))
                .orderByAsc(SysRole::getRoleId).page(new Page<>(pageIndex, pageSize));
    }

    @Override
    public SysRole queryById(Integer tenantId, Integer roleId) {
        return lambdaQuery().eq(SysRole::getTenantId, tenantId).eq(SysRole::getRoleId, roleId).one();
    }

    @Override
    public List<SysRoleMenu> queryMenus(Integer tenantId, Integer roleId) {
        return roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>()
                .eq(SysRoleMenu::getTenantId, tenantId).eq(SysRoleMenu::getRoleId, roleId)
                .orderByAsc(SysRoleMenu::getMenuId));
    }

    @Override
    public List<SysRole> queryList(Integer tenantId, RoleQuery query) {
        return lambdaQuery().eq(SysRole::getTenantId, tenantId)
                .eq(query.getRoleStatus() != null, SysRole::getRoleStatus, query.getRoleStatus())
                .and(StringUtils.isNotBlank(query.getKeyword()), conditions -> conditions
                        .like(SysRole::getRoleName, query.getKeyword()).or().like(SysRole::getRoleCode, query.getKeyword()))
                .orderByAsc(SysRole::getRoleId).list();
    }

    @Override
    public boolean codeConflict(Integer tenantId, String roleCode, Integer excludeId) {
        return lambdaQuery().eq(SysRole::getTenantId, tenantId).eq(SysRole::getRoleCode, roleCode)
                .ne(excludeId != null, SysRole::getRoleId, excludeId).exists();
    }

    @Override
    public List<SysRole> queryByIds(Integer tenantId, List<Integer> ids) {
        return ids.isEmpty() ? List.of() : lambdaQuery().eq(SysRole::getTenantId, tenantId)
                .in(SysRole::getRoleId, ids).orderByAsc(SysRole::getRoleId).list();
    }

    @Override
    public List<ScopeRoleDto> queryScopeReferences(Integer tenantId, Integer scopeId) {
        return baseMapper.queryScopeReferences(tenantId, scopeId);
    }

    @Override
    public void deleteMenus(Integer tenantId, List<Integer> roleIds) {
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>()
                .eq(SysRoleMenu::getTenantId, tenantId).in(SysRoleMenu::getRoleId, roleIds));
    }

    @Override
    public void deleteAppMenus(Integer tenantId, List<Integer> roleIds) {
        roleAppMenuMapper.delete(new LambdaQueryWrapper<SysRoleAppMenu>()
                .eq(SysRoleAppMenu::getTenantId, tenantId).in(SysRoleAppMenu::getRoleId, roleIds));
    }

    @Override
    public void deleteApps(Integer tenantId, List<Integer> roleIds) {
        roleAppMapper.delete(new LambdaQueryWrapper<SysRoleApp>()
                .eq(SysRoleApp::getTenantId, tenantId).in(SysRoleApp::getRoleId, roleIds));
    }

    @Override
    public void deleteRoles(Integer tenantId, List<Integer> roleIds) {
        lambdaUpdate().eq(SysRole::getTenantId, tenantId).in(SysRole::getRoleId, roleIds).remove();
    }

    @Override
    public void updateRole(SysRole role) {
        lambdaUpdate().eq(SysRole::getTenantId, role.getTenantId()).eq(SysRole::getRoleId, role.getRoleId())
                .set(SysRole::getRoleCode, role.getRoleCode()).set(SysRole::getRoleName, role.getRoleName())
                .set(SysRole::getRoleType, role.getRoleType())
                .set(SysRole::getRemark, role.getRemark()).set(SysRole::getUpdateBy, role.getUpdateBy())
                .set(SysRole::getUpdateTime, role.getUpdateTime()).update();
    }

    @Override
    public void updateStatus(SysRole role) {
        lambdaUpdate().eq(SysRole::getTenantId, role.getTenantId()).eq(SysRole::getRoleId, role.getRoleId())
                .set(SysRole::getRoleStatus, role.getRoleStatus()).set(SysRole::getUpdateBy, role.getUpdateBy())
                .set(SysRole::getUpdateTime, role.getUpdateTime()).update();
    }

    @Override
    public void saveMenus(List<SysRoleMenu> menus) {
        if (!menus.isEmpty()) {
            roleMenuMapper.saveMenus(menus);
        }
    }

    @Override
    public void updateTemplates(Integer tenantId, List<Integer> roleIds, Integer isTemplate, String operator, Date operationTime) {
        lambdaUpdate().eq(SysRole::getTenantId, tenantId)
                .eq(SysRole::getIsTemplate, 1 - isTemplate)
                .in(isTemplate == 1, SysRole::getRoleId, roleIds)
                .notIn(isTemplate == 0 && !roleIds.isEmpty(), SysRole::getRoleId, roleIds)
                .set(SysRole::getIsTemplate, isTemplate)
                .set(SysRole::getUpdateBy, operator).set(SysRole::getUpdateTime, operationTime).update();
    }

    @Override
    public Integer queryManagerRoleId(Integer tenantId) {
        return lambdaQuery()
                .select(SysRole::getRoleId)
                .eq(SysRole::getTenantId, tenantId)
                .eq(SysRole::getRoleCode, "sysAdmin")
                .eq(SysRole::getRoleStatus, EnableStatus.ENABLE)
                .oneOpt().map(SysRole::getRoleId).orElse(null);
    }

    @Override
    public Integer queryVisitorRoleId(Integer tenantId) {
        return lambdaQuery()
                .select(SysRole::getRoleId)
                .eq(SysRole::getTenantId, tenantId)
                .eq(SysRole::getRoleCode, "visitor")
                .eq(SysRole::getRoleStatus, EnableStatus.ENABLE)
                .oneOpt().map(SysRole::getRoleId).orElse(null);
    }

    @Override
    public List<String> queryRoleCodes(Integer tenantId, Integer userId) {
        return baseMapper.selectRoleCodes(tenantId, userId);
    }

    @Override
    public List<String> queryRoleNames(Integer tenantId, Integer userId) {
        return baseMapper.selectRoleNames(tenantId, userId);
    }

    @Override
    public List<RoleNameDto> queryRoleOptions(Integer tenantId) {
        return Collections.copyToList(lambdaQuery().select(SysRole::getRoleId, SysRole::getRoleName)
                .eq(SysRole::getTenantId, tenantId).eq(SysRole::getRoleStatus, EnableStatus.ENABLE)
                .orderByAsc(SysRole::getRoleId).list(), RoleNameDto::fromRole);
    }

    @Override
    public List<RoleNameDto> queryRoleOptions(Integer tenantId, List<Integer> ids) {
        return ids.isEmpty() ? List.of() : Collections.copyToList(lambdaQuery()
                .select(SysRole::getRoleId, SysRole::getRoleName)
                .eq(SysRole::getTenantId, tenantId).in(SysRole::getRoleId, ids).list(), RoleNameDto::fromRole);
    }

    @Override
    public void deleteMenusByMenuIds(Integer tenantId, List<Integer> menuIds) {
        if (!menuIds.isEmpty()) {
            roleMenuMapper.deleteMenusByMenuIds(tenantId, menuIds);
        }
    }

    @Override
    public void cancelScopeReference(Integer tenantId, Integer scopeId, Integer roleId, Integer menuId) {
        roleMenuMapper.update(null, new LambdaUpdateWrapper<SysRoleMenu>()
                .eq(SysRoleMenu::getTenantId, tenantId).eq(SysRoleMenu::getScopeId, scopeId)
                .eq(SysRoleMenu::getRoleId, roleId).eq(SysRoleMenu::getMenuId, menuId)
                .set(SysRoleMenu::getScopeId, null));
    }
}
