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
package com.cowave.hub.admin.domain.auth.biz;

import com.cowave.hub.admin.domain.auth.entity.SysUserToken;
import com.cowave.hub.admin.domain.auth.entity.SysUserTokenMenu;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface UserTokenBiz {

    /**
     * 创建令牌及权限
     */
    void create(SysUserToken token, List<SysUserTokenMenu> menus);

    /**
     * 更新签名后的令牌值
     */
    void updateValue(SysUserToken token);

    /**
     * 删除令牌及权限
     */
    void delete(Integer tenantId, Integer userId, Integer tokenId);

    /**
     * 标记数据范围变更
     */
    void markScopeChanged(Integer tenantId, List<Integer> scopeIds);

    /**
     * 核对已有令牌授权，标记不再受当前授权覆盖的令牌
     */
    void markAffectedTokens(Integer tenantId, List<Integer> userIds);
}
