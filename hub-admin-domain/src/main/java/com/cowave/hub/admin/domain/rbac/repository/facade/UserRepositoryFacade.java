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
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.entity.SysUserDept;
import com.cowave.hub.admin.domain.rbac.entity.SysUserDiagram;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptUserDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.RoleUserDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserNameDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserDto;
import com.cowave.hub.admin.domain.rbac.entity.query.DeptUserQuery;
import com.cowave.hub.admin.domain.rbac.entity.query.RoleUserQuery;
import com.cowave.hub.admin.domain.rbac.entity.query.UserQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.TenantManagerVo;

import java.util.List;
import com.cowave.hub.admin.domain.rbac.entity.query.AccountQuery;

/**
 * @author shanhuiming
 */
public interface UserRepositoryFacade {

    /**
     * 成员列表
     */
    Page<UserDto> queryMemberList(Integer tenantId, UserQuery query, long pageIndex, long pageSize);

    /**
     * 成员详情
     */
    UserDto queryMemberInfo(Integer tenantId, Integer userId);

    /**
     * 成员导出
     */
    List<UserDto> queryMemberList(Integer tenantId, UserQuery query);

    /**
     * 查询成员直属汇报关系
     */
    List<SysUserDiagram> queryMemberDiagram(Integer tenantId);

    /**
     * 查询成员直属汇报对象id
     */
    List<Integer> queryMemberParentIds(Integer tenantId, Integer userId);

    /**
     * 查询成员任职
     */
    List<SysUserDept> queryMemberPosts(Integer tenantId, Integer userId);

    /**
     * 查询成员角色id
     */
    List<Integer> queryMemberRoleIds(Integer tenantId, Integer userId);

    /**
     * 成员选项（未加入），上限20条
     */
    List<UserNameDto> queryMemberOptions(Integer tenantId, String keyword);

    /**
     * 账号列表
     */
    Page<SysUser> queryAccountList(AccountQuery query, long pageIndex, long pageSize);

    /**
     * 账号导出
     */
    List<SysUser> queryAccountList(AccountQuery query);

    /**
     * 按id查询账号
     */
    SysUser queryAccountById(Integer userId);

    /**
     * 按id查询账号基本信息
     */
    List<SysUser> queryAccountsByIds(List<Integer> userIds);

    /**
     * 按账号查询账号
     */
    SysUser queryByAccount(String userAccount);

    /**
     * 检查账号是否已被使用，包含逻辑删除用户
     */
    boolean accountConflict(String userAccount);

    /**
     * 管理员候选，上限20条
     */
    List<TenantManagerVo> queryManagerOptions(String keyword);

    /**
     * 查询成员汇报对象名称
     */
    List<String> queryMemberParentNames(Integer tenantId, Integer userId);

    /**
     * 按范围查询接收人
     */
    List<UserNameDto> queryRecipients(Integer tenantId, boolean all,
                                      List<Integer> userIds, List<Integer> deptIds, List<Integer> roleIds);

    /**
     * 按id查询账号联系方式，tenantId 为空时不限制租户成员范围
     */
    List<SysUser> queryAccountContactsByIds(Integer tenantId, List<Integer> userIds);

    /**
     * 按全局账号查询有效租户成员
     */
    List<SysUser> queryEnabledMembersByAccounts(Integer tenantId, List<String> accounts);

    /**
     * 按id查询账号名称
     */
    List<UserNameDto> queryMemberNameOptions(Integer tenantId, List<Integer> userIds);

    /**
     * 查询通讯录成员选项
     */
    List<UserNameDto> queryMemberNameOptions(Integer tenantId);

    /**
     * 查询成员部门归属
     */
    List<SysUserDept> queryMemberDepts(Integer tenantId);

    /**
     * 统计岗位关联的人员记录
     */
    long countPostMembers(Integer tenantId, List<Integer> postIds);

    /**
     * 查询岗位流程候选人
     */
    List<UserNameDto> queryCandidatesByPostCode(Integer tenantId, String postCode);

    /**
     * 查询角色成员
     */
    Page<RoleUserDto> queryRoleMembers(Integer tenantId, RoleUserQuery query, boolean granted, long pageIndex, long pageSize);

    /**
     * 统计有效成员候选，排除虚拟账号
     */
    long countMemberCandidates(Integer tenantId, List<Integer> userIds);

    /**
     * 部门成员
     */
    Page<DeptUserDto> queryDeptMembers(Integer tenantId, DeptUserQuery query, boolean joined, long pageIndex, long pageSize);

    /**
     * 部门流程候选人
     */
    List<UserNameDto> queryCandidatesByDeptCode(Integer tenantId, String deptCode);
}
