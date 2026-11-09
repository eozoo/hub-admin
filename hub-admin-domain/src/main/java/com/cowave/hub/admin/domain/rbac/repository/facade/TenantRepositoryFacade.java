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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.rbac.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac.entity.SysTenantUser;
import com.cowave.hub.admin.domain.rbac.entity.dto.TenantAccessDto;
import com.cowave.hub.admin.domain.rbac.entity.query.TenantQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.TenantManagerVo;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface TenantRepositoryFacade {

    /**
     * 列表
     */
    Page<SysTenant> queryList(TenantQuery query, long pageIndex, long pageSize);

    /**
     * id查询
     */
    SysTenant queryById(Integer tenantId);

    /**
     * 租户选项
     */
    List<SysTenant> queryTenantOptions();

    /**
     * 管理员列表
     */
    Page<TenantManagerVo> queryListManager(Integer tenantId, long pageIndex, long pageSize);

    /**
     * 查询租户成员关系
     */
    SysTenantUser queryMember(Integer tenantId, Integer userId);

    /**
     * 编码冲突
     */
    boolean conflictByCode(String tenantCode);

    /**
     * 查询公共访客租户
     */
    SysTenant queryPublicTenant();

    /**
     * 查询登录租户上下文
     */
    TenantAccessDto queryLoginTenant(Integer userId);

    /**
     * 查询用户在指定租户的有效成员关系
     */
    TenantAccessDto queryTenantAccess(Integer userId, Integer tenantId);

    /**
     * 查询账号的租户成员关系
     */
    List<SysTenantUser> queryUserMemberships(List<Integer> userIds);

    /**
     * 成员编码冲突
     */
    boolean memberCodeConflict(Integer tenantId, String userCode, Integer excludeUserId);
}
