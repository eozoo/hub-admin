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
/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.cowave.hub.admin.domain.rbac.repository.facade;

import com.cowave.hub.admin.domain.rbac.entity.SysMenu;
import com.cowave.hub.admin.domain.rbac.entity.dto.ApiPermitMenu;
import com.cowave.hub.admin.domain.rbac.entity.dto.PermitScopeDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.TokenUserPermitDto;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface MenuRepositoryFacade {

    /**
     * 查询列表
     */
    List<SysMenu> queryList(Integer tenantId);

    /**
     * 查询详情
     */
    SysMenu queryById(Integer tenantId, Integer menuId);

    /**
     * 查询管理员菜单
     */
    List<SysMenu> queryMenusByAdmin(Integer tenantId);

    /**
     * 查询用户授权菜单
     */
    List<SysMenu> queryMenusByUser(Integer tenantId, Integer userId);

    /**
     * 查询当前用户可授权给 API 令牌的菜单及权限
     */
    List<ApiPermitMenu> queryApiPermits(Integer tenantId, Integer userId, boolean admin);

    /**
     * 查询用户权限及数据范围
     */
    List<PermitScopeDto> queryPermitScopes(Integer tenantId, Integer userId);

    /**
     * 按id查询菜单
     */
    List<SysMenu> queryByIds(Integer tenantId, List<Integer> ids);

    /**
     * 查询令牌所属用户的当前有效授权
     */
    List<TokenUserPermitDto> queryTokenUserPermits(Integer tenantId, List<Integer> userIds);
}
