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
package com.cowave.hub.admin.domain.auth.repository.facade;

import com.cowave.hub.admin.domain.auth.entity.SysUserToken;
import com.cowave.hub.admin.domain.auth.entity.SysUserTokenMenu;
import com.cowave.hub.admin.domain.auth.entity.dto.ScopeTokenDto;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface UserTokenRepositoryFacade {

    /**
     * 查询当前用户在租户下的令牌
     */
    List<SysUserToken> queryByUser(Integer tenantId, Integer userId);

    /**
     * 查询令牌权限
     */
    List<SysUserTokenMenu> queryMenus(Integer tenantId, List<Integer> tokenIds);

    /**
     * 查询用户拥有的令牌
     */
    SysUserToken queryOwned(Integer tenantId, Integer userId, Integer tokenId);

    /**
     * 数据范围引用
     */
    List<ScopeTokenDto> queryScopeReferences(Integer tenantId, Integer scopeId);

    /**
     * 查询待核对权限的令牌，空租户表示全部租户，空用户列表表示不限用户
     */
    List<SysUserToken> queryPermissionCheckTokens(Integer tenantId, List<Integer> userIds);
}
