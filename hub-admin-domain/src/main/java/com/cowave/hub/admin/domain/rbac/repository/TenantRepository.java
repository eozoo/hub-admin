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
import com.cowave.hub.admin.domain.rbac.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac.entity.SysTenantUser;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac.repository.facade.TenantRepositoryFacade;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface TenantRepository extends TenantRepositoryFacade, IService<SysTenant> {

    /**
     * 初始化租户数据
     */
    void initializeTenant(SysTenant tenant, String managerRoleName);

    /**
     * 修改租户资料
     */
    boolean updateTenant(SysTenant tenant);

    /**
     * 修改租户状态
     */
    void updateTenantStatus(SysTenant tenant, EnableStatus status);

    /**
     * 加入或恢复租户成员
     */
    int joinMember(SysTenantUser member);

    /**
     * 原子增加人数，返回影响行数；达到上限时返回0
     */
    int incrementUserCount(Integer tenantId);

    /**
     * 创建租户成员关系
     */
    void createMember(SysTenantUser member);

    /**
     * 移除成员，返回本次离开人数
     */
    int leaveMembers(Integer tenantId, List<Integer> userIds, String operator, Date operationTime);

    /**
     * 减少租户人数
     */
    void decrementUserCount(Integer tenantId, int amount);

    /**
     * 修改成员资料
     */
    void updateMember(SysTenantUser member);

    /**
     * 修改成员状态
     */
    void updateMemberStatus(SysTenantUser member);
}
