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
package com.cowave.hub.admin.service.rbac;

import com.cowave.hub.admin.domain.rbac2.entity.pto.RoleNamePto;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.rbac.entity.SysRole;
import com.cowave.hub.admin.domain.rbac.entity.pto.RoleInfoPto;
import com.cowave.hub.admin.domain.rbac.entity.pto.RoleUserPto;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleMenuUpdate;
import com.cowave.hub.admin.domain.rbac.entity.query.RoleQuery;
import com.cowave.hub.admin.domain.rbac.entity.query.RoleUserQuery;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleUserUpdate;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysRoleService {

    /**
     * 列表
     */
    Page<SysRole> list(String tenantId, RoleQuery query);

    /**
     * 详情
     */
    RoleInfoPto info(String tenantId, Integer roleId);

    /**
     * 新增
     */
    void add(String tenantId, SysRole sysRole);

    /**
     * 删除
     */
    void delete(String tenantId, List<Integer> roleIds);

    /**
     * 修改
     */
    void edit(String tenantId, SysRole sysRole);

    /**
     * 修改角色菜单
     */
    void updateMenus(String tenantId, RoleMenuUpdate roleUpdate);

    /**
     * 授权用户
     */
    void grantUser(String tenantId, RoleUserUpdate roleUpdate);

    /**
     * 取消用户
     */
    void cancelUser(String tenantId, RoleUserUpdate roleUpdate);

    /**
     * 用户列表（已授权）
     */
    Page<RoleUserPto> queryAuthedUser(String tenantId, RoleUserQuery query);

    /**
     * 用户列表（未授权）
     */
    Page<RoleUserPto> queryUnAuthedUser(String tenantId, RoleUserQuery query);

    /**
     * 角色名称查询
     */
    List<String> queryNames(String tenantId, List<Integer> userIds);

    /**
     * 角色选项
     */
    List<RoleNamePto> roleOptions();

}
