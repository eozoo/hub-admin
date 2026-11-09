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
import com.cowave.hub.admin.domain.rbac.entity.SysScope;
import com.cowave.hub.admin.domain.rbac.entity.SysScopeMenu;
import com.cowave.hub.admin.domain.rbac.repository.facade.ScopeRepositoryFacade;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface ScopeRepository extends ScopeRepositoryFacade, IService<SysScope> {

    /**
     * 删除
     */
    void delete(Integer tenantId, List<Integer> scopeIds);

    /**
     * 修改
     */
    void updateName(SysScope scope);

    /**
     * 修改权限内容
     */
    void updateContent(SysScope scope);

    /**
     * 清理适用菜单
     */
    void deleteMenus(Integer tenantId, List<Integer> scopeIds);

    /**
     * 保存适用菜单
     */
    void saveMenus(List<SysScopeMenu> menus);
    /**
     * 清理已删除菜单的适用关系
     */
    void deleteMenusByMenuIds(Integer tenantId, List<Integer> menuIds);
}
