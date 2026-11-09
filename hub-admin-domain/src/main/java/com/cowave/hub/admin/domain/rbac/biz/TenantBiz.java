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

import com.cowave.hub.admin.domain.rbac.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac.entity.SysTenantUser;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface TenantBiz {

    /**
     * 新增
     */
    void create(SysTenant tenant);

    /**
     * 修改
     */
    void update(SysTenant tenant);

    /**
     * 修改状态
     */
    void updateStatus(SysTenant tenant, EnableStatus status);

    /**
     * 授权管理员
     */
    void grantManager(SysTenant tenant, SysUser user, String grantBy, Date grantedTime);

    /**
     * 移除管理员
     */
    void removeManager(SysTenant tenant, List<Integer> userIds);

    /**
     * 加入成员
     */
    void joinMember(SysTenant tenant, List<SysUser> users, String operator, Date operationTime);

    /**
     * 移除成员
     */
    void removeMember(SysTenant tenant, List<Integer> userIds, String operator, Date operationTime);

    /**
     * 修改成员状态
     */
    void updateMemberStatus(SysTenant tenant, SysTenantUser member);

    /**
     * 加入公共租户并授予访客角色
     */
    void grantPublicVisitor(SysUser user, String grantBy, Date grantedTime);

    /**
     * 创建租户成员关系
     */
    void createMember(SysTenantUser member);

    /**
     * 移除被注销账号的全部租户成员关系
     */
    void removeAccountMembers(List<Integer> userIds, String operator, Date operationTime);

}
