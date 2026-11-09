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
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.entity.SysUserDept;
import com.cowave.hub.admin.domain.rbac.entity.SysUserDiagram;
import com.cowave.hub.admin.domain.rbac.entity.SysUserRole;
import com.cowave.hub.admin.domain.rbac.repository.facade.UserRepositoryFacade;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface UserRepository extends UserRepositoryFacade, IService<SysUser> {

    /**
     * 注销账号
     */
    void deleteAccounts(List<Integer> ids, String operator, Date operationTime);

    /**
     * 修改账号资料
     */
    void updateAccount(SysUser account);

    /**
     * 修改账号状态
     */
    void updateAccountStatus(SysUser account);

    /**
     * 清理成员角色
     */
    void deleteMemberRoles(Integer tenantId, List<Integer> userIds);

    /**
     * 清理成员任职
     */
    void deleteMemberPosts(Integer tenantId, List<Integer> userIds);

    /**
     * 清理成员汇报关系，包含下级引用
     */
    void deleteMemberRelations(Integer tenantId, List<Integer> userIds);

    /**
     * 清理成员直属汇报对象
     */
    void deleteMemberParents(Integer tenantId, Integer userId);

    /**
     * 保存成员任职
     */
    void saveMemberPosts(List<SysUserDept> memberships);

    /**
     * 保存成员直属汇报关系
     */
    void saveMemberParents(List<SysUserDiagram> parents);

    /**
     * 授予成员角色
     */
    void grantMemberRole(SysUserRole userRole);

    /**
     * 撤销成员角色
     */
    void removeMemberRoles(Integer tenantId, Integer roleId, List<Integer> userIds);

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

    /**
     * 删除指定角色的成员授权
     */
    void deleteRoleMembers(Integer tenantId, List<Integer> roleIds);

    /**
     * 批量授予成员角色
     */
    void grantMemberRoles(Integer tenantId, Integer roleId, List<Integer> userIds, String operator, Date operationTime);

    /**
     * 添加部门成员
     */
    void addDeptMembers(Integer tenantId, Integer deptId, List<SysUserDept> memberships);

    /**
     * 修改部门负责人
     */
    void updateMemberDeptLeader(Integer tenantId, Integer deptId, Integer userId, boolean leader);

    /**
     * 移除部门成员，userIds为空时清理部门全部成员
     */
    void removeDeptMembers(Integer tenantId, List<Integer> deptIds, List<Integer> userIds);

    /**
     * 清理部门岗位任职
     */
    void removeDeptPosts(Integer tenantId, Integer deptId, List<Integer> postIds);

    /**
     * 移除岗位前为没有其他任职的人员保留无岗位部门关系
     */
    void preserveDeptMembers(Integer tenantId, Integer deptId, List<Integer> postIds);
}
