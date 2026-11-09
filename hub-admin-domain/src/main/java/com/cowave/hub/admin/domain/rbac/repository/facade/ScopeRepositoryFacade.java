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
import com.cowave.hub.admin.domain.rbac.entity.SysScope;
import com.cowave.hub.admin.domain.rbac.entity.SysScopeMenu;
import com.cowave.hub.admin.domain.rbac.entity.query.ScopeQuery;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface ScopeRepositoryFacade {

    /**
     * 列表
     */
    Page<SysScope> queryList(Integer tenantId, ScopeQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    SysScope queryById(Integer tenantId, Integer scopeId);

    /**
     * 按id查询数据范围
     */
    List<SysScope> queryByIds(Integer tenantId, List<Integer> ids);

    /**
     * 查询范围选项
     */
    List<SysScope> queryOptions(Integer tenantId);

    /**
     * 查询适用菜单
     */
    List<Integer> queryMenuIds(Integer tenantId, Integer scopeId);

    /**
     * 查询含下级操作的适用关系
     */
    List<SysScopeMenu> queryMatchedMenus(Integer tenantId);

    /**
     * 是否存在超出适用菜单的已有授权
     */
    boolean referencesConflict(Integer tenantId);
}
