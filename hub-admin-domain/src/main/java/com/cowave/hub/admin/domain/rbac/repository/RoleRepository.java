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
package com.cowave.hub.admin.domain.rbac.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.rbac.entity.SysRole;
import com.cowave.hub.admin.domain.rbac.entity.SysRoleMenu;
import com.cowave.hub.admin.domain.rbac.repository.facade.RoleRepositoryFacade;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface RoleRepository extends RoleRepositoryFacade, IService<SysRole> {

    /**
     * 删除角色菜单
     */
    void deleteMenus(Integer tenantId, List<Integer> roleIds);

    /**
     * 删除角色应用菜单授权
     */
    void deleteAppMenus(Integer tenantId, List<Integer> roleIds);

    /**
     * 删除角色应用授权
     */
    void deleteApps(Integer tenantId, List<Integer> roleIds);
    /**
     * 删除角色
     */
    void deleteRoles(Integer tenantId, List<Integer> roleIds);

    /**
     * 修改
     */
    void updateRole(SysRole role);

    /**
     * 修改状态
     */
    void updateStatus(SysRole role);

    /**
     * 保存菜单授权
     */
    void saveMenus(List<SysRoleMenu> menus);

    /**
     * 更新模板标记，取消时排除所选角色
     */
    void updateTemplates(Integer tenantId, List<Integer> roleIds, Integer isTemplate, String operator, Date operationTime);

    /**
     * 删除指定菜单的角色授权
     */
    void deleteMenusByMenuIds(Integer tenantId, List<Integer> menuIds);

    /**
     * 解除数据范围引用，保留菜单授权
     */
    void cancelScopeReference(Integer tenantId, Integer scopeId, Integer roleId, Integer menuId);
}
