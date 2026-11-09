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

import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.entity.SysUserRole;
import com.cowave.hub.admin.domain.rbac.entity.command.UserPostUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.UserRoleUpdate;

import java.util.Date;
import java.util.List;
import java.util.Set;
import com.cowave.hub.admin.domain.rbac.entity.SysTenantUser;

/**
 * @author shanhuiming
 */
public interface UserBiz {

    /**
     * 修改成员信息
     */
    void updateMember(SysTenantUser member, Set<Integer> parentIds);

    /**
     * 修改成员岗位
     */
    void updateMemberPost(Integer tenantId, UserPostUpdate postUpdate);

    /**
     * 修改成员角色授权
     */
    void updateMemberRole(Integer tenantId, UserRoleUpdate roleUpdate, String operator, Date operationTime);

    /**
     * 创建账号
     */
    void createAccount(SysUser account);

    /**
     * 修改账号资料
     */
    void updateAccount(SysUser account);

    /**
     * 修改账号状态
     */
    void updateAccountStatus(SysUser account);

    /**
     * 注销账号
     */
    void deleteAccount(List<SysUser> users, String operator, Date operationTime);

    /**
     * 授予成员角色
     */
    void grantMemberRole(SysUserRole userRole);

    /**
     * 更新账号个人资料
     */
    void updateAccountProfile(SysUser account);

    /**
     * 更新账号MFA密钥，空表示关闭
     */
    void updateAccountMfa(SysUser account);

    /**
     * 更新账号头像
     */
    void updateAccountAvatar(SysUser account);

}
