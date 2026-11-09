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
package com.cowave.hub.admin.domain.auth.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.auth.entity.SysUserToken;
import com.cowave.hub.admin.domain.auth.entity.SysUserTokenMenu;
import com.cowave.hub.admin.domain.auth.repository.facade.UserTokenRepositoryFacade;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface UserTokenRepository extends UserTokenRepositoryFacade, IService<SysUserToken> {

    /**
     * 创建令牌权限
     */
    void createMenus(Integer tokenId, List<SysUserTokenMenu> menus);

    /**
     * 删除令牌
     */
    boolean delete(Integer tenantId, Integer userId, Integer tokenId);

    /**
     * 删除令牌权限
     */
    void deleteMenus(Integer tenantId, Integer tokenId);

    /**
     * 标记数据范围变更
     */
    void markScopeChanged(Integer tenantId, List<Integer> scopeIds);

    /**
     * 标记已有令牌授权受到影响
     */
    void markPermissionChanged(List<Integer> tokenIds);
}
