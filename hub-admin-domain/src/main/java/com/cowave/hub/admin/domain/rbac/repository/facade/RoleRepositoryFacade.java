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
package com.cowave.hub.admin.domain.rbac.repository.facade;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.rbac.entity.SysRole;
import com.cowave.hub.admin.domain.rbac.entity.SysRoleMenu;
import com.cowave.hub.admin.domain.rbac.entity.dto.RoleNameDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.ScopeRoleDto;
import com.cowave.hub.admin.domain.rbac.entity.query.RoleQuery;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface RoleRepositoryFacade {

    /**
     * 查询列表
     */
    Page<SysRole> queryList(Integer tenantId, RoleQuery query, long pageIndex, long pageSize);

    /**
     * 查询详情
     */
    SysRole queryById(Integer tenantId, Integer roleId);

    /**
     * 查询菜单授权
     */
    List<SysRoleMenu> queryMenus(Integer tenantId, Integer roleId);

    /**
     * 查询列表
     */
    List<SysRole> queryList(Integer tenantId, RoleQuery query);

    /**
     * 编码冲突
     */
    boolean codeConflict(Integer tenantId, String roleCode, Integer excludeId);

    /**
     * 按id查询角色
     */
    List<SysRole> queryByIds(Integer tenantId, List<Integer> ids);

    /**
     * 查询租户管理员角色
     */
    Integer queryManagerRoleId(Integer tenantId);

    /**
     * 查询租户访客角色
     */
    Integer queryVisitorRoleId(Integer tenantId);

    /**
     * 查询用户角色编码
     */
    List<String> queryRoleCodes(Integer tenantId, Integer userId);

    /**
     * 查询用户角色名称
     */
    List<String> queryRoleNames(Integer tenantId, Integer userId);

    /**
     * 查询可选角色
     */
    List<RoleNameDto> queryRoleOptions(Integer tenantId);

    /**
     * 按id查询名称
     */
    List<RoleNameDto> queryRoleOptions(Integer tenantId, List<Integer> ids);

    /**
     * 数据范围引用
     */
    List<ScopeRoleDto> queryScopeReferences(Integer tenantId, Integer scopeId);
}
