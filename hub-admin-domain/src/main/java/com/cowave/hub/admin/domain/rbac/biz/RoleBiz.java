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
package com.cowave.hub.admin.domain.rbac.biz;

import com.cowave.hub.admin.domain.rbac.entity.SysRole;
import com.cowave.hub.admin.domain.rbac.entity.SysRoleMenu;
import com.cowave.hub.admin.domain.rbac.entity.command.ScopeReferenceCancel;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface RoleBiz {

    /**
     * 新增
     */
    void add(SysRole role);

    /**
     * 删除
     */
    void delete(Integer tenantId, List<Integer> roleIds);

    /**
     * 修改
     */
    void update(SysRole role);

    /**
     * 修改状态
     */
    void updateStatus(SysRole role);

    /**
     * 修改菜单授权
     */
    void updateMenus(Integer tenantId, Integer roleId, List<SysRoleMenu> menus);

    /**
     * 设置角色模板
     */
    void updateTemplates(Integer tenantId, List<Integer> roleIds, String operator, Date operationTime);

    /**
     * 授权成员
     */
    void grantMembers(SysRole role, List<Integer> userIds, String operator, Date operationTime);

    /**
     * 移除成员
     */
    void removeMembers(SysRole role, List<Integer> userIds);

    /**
     * 解除数据范围引用
     */
    void cancelScopeReferences(Integer tenantId, ScopeReferenceCancel referenceCancel);
}
