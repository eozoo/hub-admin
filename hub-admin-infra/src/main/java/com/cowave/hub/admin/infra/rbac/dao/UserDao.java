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
package com.cowave.hub.admin.infra.rbac.dao;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.entity.SysUserDept;
import com.cowave.hub.admin.domain.rbac.entity.SysUserDiagram;
import com.cowave.hub.admin.domain.rbac.entity.SysUserRole;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptUserDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.RoleUserDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserNameDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserDto;
import com.cowave.hub.admin.domain.rbac.entity.query.DeptUserQuery;
import com.cowave.hub.admin.domain.rbac.entity.query.RoleUserQuery;
import com.cowave.hub.admin.domain.rbac.entity.query.UserQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.TenantManagerVo;
import com.cowave.hub.admin.domain.rbac.enums.AccountType;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac.repository.UserRepository;
import com.cowave.hub.admin.infra.rbac.mapper.UserMapper;
import com.cowave.hub.admin.infra.rbac.mapper.UserDeptMapper;
import com.cowave.hub.admin.infra.rbac.mapper.UserDiagramMapper;
import com.cowave.hub.admin.infra.rbac.mapper.UserRoleMapper;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import com.cowave.hub.admin.domain.rbac.entity.query.AccountQuery;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class UserDao extends ServiceImpl<UserMapper, SysUser> implements UserRepository {
    private final UserDiagramMapper userDiagramMapper;
    private final UserRoleMapper userRoleMapper;
    private final UserDeptMapper userDeptMapper;

    @Override
    public Page<UserDto> queryMemberList(Integer tenantId, UserQuery query, long pageIndex, long pageSize) {
        Page<UserDto> page = new Page<>(pageIndex, pageSize);
        page.setRecords(baseMapper.queryMemberList(page, tenantId, memberListQuery(tenantId, query)));
        return page;
    }

    @Override
    public UserDto queryMemberInfo(Integer tenantId, Integer userId) {
        QueryWrapper<SysUser> wrapper = new QueryWrapper<SysUser>().eq("u.is_delete", 0)
                .eq("u.user_id", userId);
        List<UserDto> users = baseMapper.queryMemberList(null, tenantId, wrapper);
        return users.isEmpty() ? null : users.get(0);
    }

    @Override
    public List<UserDto> queryMemberList(Integer tenantId, UserQuery query) {
        return baseMapper.queryMemberList(null, tenantId, memberListQuery(tenantId, query));
    }

    @Override
    public List<SysUserDiagram> queryMemberDiagram(Integer tenantId) {
        return userDiagramMapper.selectList(new LambdaQueryWrapper<SysUserDiagram>()
                .eq(SysUserDiagram::getTenantId, tenantId).eq(SysUserDiagram::getRelationType, "direct")
                .orderByAsc(SysUserDiagram::getParentId, SysUserDiagram::getUserId));
    }

    @Override
    public List<Integer> queryMemberParentIds(Integer tenantId, Integer userId) {
        return Collections.copyToList(userDiagramMapper.selectList(new LambdaQueryWrapper<SysUserDiagram>()
                .select(SysUserDiagram::getParentId).eq(SysUserDiagram::getTenantId, tenantId)
                .eq(SysUserDiagram::getUserId, userId).eq(SysUserDiagram::getRelationType, "direct")
                .orderByAsc(SysUserDiagram::getParentId)), SysUserDiagram::getParentId);
    }

    @Override
    public List<SysUserDept> queryMemberPosts(Integer tenantId, Integer userId) {
        return userDeptMapper.selectList(new LambdaQueryWrapper<SysUserDept>().eq(SysUserDept::getTenantId, tenantId)
                .eq(SysUserDept::getUserId, userId).orderByAsc(SysUserDept::getDeptId, SysUserDept::getPostId));
    }

    @Override
    public List<Integer> queryMemberRoleIds(Integer tenantId, Integer userId) {
        return Collections.copyToList(userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getTenantId, tenantId).eq(SysUserRole::getUserId, userId)), SysUserRole::getRoleId);
    }

    @Override
    public List<UserNameDto> queryMemberOptions(Integer tenantId, String keyword) {
        return baseMapper.queryMemberOptions(tenantId, keyword);
    }

    @Override
    public void deleteAccounts(List<Integer> ids, String operator, java.util.Date operationTime) {
        lambdaUpdate().in(SysUser::getUserId, ids).set(SysUser::getIsDelete, 1)
                .set(SysUser::getUserStatus, EnableStatus.DISABLE)
                .set(SysUser::getUpdateBy, operator).set(SysUser::getUpdateTime, operationTime).update();
    }

    @Override
    public void updateAccount(SysUser account) {
        lambdaUpdate().eq(SysUser::getUserId, account.getUserId()).set(SysUser::getUserName, account.getUserName())
                .set(SysUser::getUserType, account.getUserType()).set(SysUser::getUserNick, account.getUserNick())
                .set(SysUser::getUserSex, account.getUserSex()).set(SysUser::getUserPhone, account.getUserPhone())
                .set(SysUser::getUserEmail, account.getUserEmail())
                .set(SysUser::getRemark, account.getRemark()).set(SysUser::getUpdateBy, account.getUpdateBy())
                .set(SysUser::getUpdateTime, account.getUpdateTime()).update();
    }

    @Override
    public void updateAccountStatus(SysUser account) {
        lambdaUpdate().eq(SysUser::getUserId, account.getUserId()).set(SysUser::getUserStatus, account.getUserStatus())
                .set(SysUser::getUpdateBy, account.getUpdateBy()).set(SysUser::getUpdateTime, account.getUpdateTime()).update();
    }

    @Override
    public void deleteMemberRoles(Integer tenantId, List<Integer> userIds) {
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getTenantId, tenantId)
                .in(SysUserRole::getUserId, userIds));
    }

    @Override
    public void deleteMemberPosts(Integer tenantId, List<Integer> userIds) {
        userDeptMapper.delete(new LambdaQueryWrapper<SysUserDept>().eq(SysUserDept::getTenantId, tenantId)
                .in(SysUserDept::getUserId, userIds));
    }

    @Override
    public void deleteMemberRelations(Integer tenantId, List<Integer> userIds) {
        userDiagramMapper.delete(new LambdaQueryWrapper<SysUserDiagram>().eq(SysUserDiagram::getTenantId, tenantId)
                .and(q -> q.in(SysUserDiagram::getUserId, userIds).or().in(SysUserDiagram::getParentId, userIds)));
    }

    @Override
    public void deleteMemberParents(Integer tenantId, Integer userId) {
        userDiagramMapper.delete(new LambdaQueryWrapper<SysUserDiagram>().eq(SysUserDiagram::getTenantId, tenantId)
                .eq(SysUserDiagram::getUserId, userId).eq(SysUserDiagram::getRelationType, "direct"));
    }

    @Override
    public void saveMemberPosts(List<SysUserDept> memberships) {
        for (SysUserDept membership : memberships) {
            userDeptMapper.insert(membership);
        }
    }

    @Override
    public void saveMemberParents(List<SysUserDiagram> parents) {
        for (SysUserDiagram parent : parents) {
            userDiagramMapper.insert(parent);
        }
    }

    @Override
    public Page<SysUser> queryAccountList(AccountQuery query, long pageIndex, long pageSize) {
        return lambdaQuery()
                .and(StringUtils.isNotBlank(query.getKeyword()), wrapper -> wrapper
                        .like(SysUser::getUserName, query.getKeyword()).or().like(SysUser::getUserAccount, query.getKeyword()))
                .like(StringUtils.isNotBlank(query.getUserPhone()), SysUser::getUserPhone, query.getUserPhone())
                .eq(query.getUserType() != null, SysUser::getUserType, query.getUserType())
                .eq(query.getUserStatus() != null, SysUser::getUserStatus, query.getUserStatus())
                .orderByAsc(SysUser::getUserId).page(new Page<>(pageIndex, pageSize));
    }

    @Override
    public List<SysUser> queryAccountList(AccountQuery query) {
        return lambdaQuery()
                .and(StringUtils.isNotBlank(query.getKeyword()), wrapper -> wrapper
                        .like(SysUser::getUserName, query.getKeyword()).or().like(SysUser::getUserAccount, query.getKeyword()))
                .like(StringUtils.isNotBlank(query.getUserPhone()), SysUser::getUserPhone, query.getUserPhone())
                .eq(query.getUserType() != null, SysUser::getUserType, query.getUserType())
                .eq(query.getUserStatus() != null, SysUser::getUserStatus, query.getUserStatus())
                .orderByAsc(SysUser::getUserId).list();
    }

    @Override
    public SysUser queryAccountById(Integer userId) {
        return getById(userId);
    }

    @Override
    public List<SysUser> queryAccountsByIds(List<Integer> userIds) {
        return userIds.isEmpty() ? List.of() : lambdaQuery()
                .select(SysUser::getUserId, SysUser::getUserName,
                        SysUser::getUserAccount, SysUser::getUserType, SysUser::getUserStatus)
                .in(SysUser::getUserId, userIds).list();
    }

    @Override
    public SysUser queryByAccount(String userAccount) {
        return lambdaQuery()
                .eq(SysUser::getUserAccount, userAccount)
                .one();
    }

    @Override
    public boolean accountConflict(String userAccount) {
        return baseMapper.countByAccount(userAccount) > 0;
    }

    @Override
    public List<TenantManagerVo> queryManagerOptions(String keyword) {
        List<SysUser> users = lambdaQuery()
                .select(SysUser::getUserId, SysUser::getUserAccount,
                        SysUser::getUserName, SysUser::getUserAvatar, SysUser::getUserPhone, SysUser::getUserEmail)
                .eq(SysUser::getUserStatus, EnableStatus.ENABLE)
                .gt(SysUser::getUserType, AccountType.VIRTUAL)
                .and(StringUtils.isNotBlank(keyword),
                        wrapper -> wrapper.like(SysUser::getUserAccount, keyword).or().like(SysUser::getUserName, keyword))
                .orderByAsc(SysUser::getUserAccount).last("limit 20").list();
        return Collections.copyToList(users, TenantManagerVo::fromUser);
    }

    @Override
    public List<String> queryMemberParentNames(Integer tenantId, Integer userId) {
        return userDiagramMapper.selectParentNames(tenantId, userId);
    }

    @Override
    public List<UserNameDto> queryRecipients(
            Integer tenantId, boolean all, List<Integer> userIds, List<Integer> deptIds, List<Integer> roleIds) {
        return baseMapper.queryRecipients(tenantId, all, userIds, deptIds, roleIds, AccountType.VIRTUAL.getVal());
    }

    @Override
    public List<SysUser> queryAccountContactsByIds(Integer tenantId, List<Integer> userIds) {
        return userIds.isEmpty() ? List.of() : lambdaQuery()
                .select(SysUser::getUserId, SysUser::getUserName, SysUser::getUserEmail, SysUser::getUserPhone)
                .in(SysUser::getUserId, userIds)
                .eq(SysUser::getUserStatus, EnableStatus.ENABLE)
                .gt(SysUser::getUserType, AccountType.VIRTUAL)
                .exists(tenantId != null, "SELECT 1 FROM sys_tenant_user m WHERE m.user_id = sys_user.user_id "
                        + "AND m.tenant_id = {0} AND m.status = 1 AND m.leave_time IS NULL", tenantId)
                .orderByAsc(SysUser::getUserId).list();
    }

    @Override
    public List<SysUser> queryEnabledMembersByAccounts(Integer tenantId, List<String> accounts) {
        return accounts.isEmpty() ? List.of() : lambdaQuery()
                .select(SysUser::getUserId, SysUser::getUserAccount, SysUser::getUserName, SysUser::getUserType)
                .in(SysUser::getUserAccount, accounts)
                .eq(SysUser::getUserStatus, EnableStatus.ENABLE)
                .exists("SELECT 1 FROM sys_tenant_user m WHERE m.user_id = sys_user.user_id "
                        + "AND m.tenant_id = {0} AND m.status = 1 AND m.leave_time IS NULL", tenantId)
                .list();
    }

    @Override
    public List<UserNameDto> queryMemberNameOptions(Integer tenantId, List<Integer> userIds) {
        return userIds.isEmpty() ? List.of() : Collections.copyToList(lambdaQuery()
                .select(SysUser::getUserId, SysUser::getUserName, SysUser::getUserAccount, SysUser::getUserAvatar)
                .in(SysUser::getUserId, userIds)
                .exists("SELECT 1 FROM sys_tenant_user m WHERE m.user_id = sys_user.user_id AND m.tenant_id = {0}", tenantId)
                .list(), UserNameDto::fromUser);
    }

    @Override
    public List<UserNameDto> queryMemberNameOptions(Integer tenantId) {
        return baseMapper.queryDirectoryUsers(tenantId);
    }

    @Override
    public List<SysUserDept> queryMemberDepts(Integer tenantId) {
        return userDeptMapper.selectList(new LambdaQueryWrapper<SysUserDept>()
                .select(SysUserDept::getUserId, SysUserDept::getDeptId)
                .eq(SysUserDept::getTenantId, tenantId)
                .orderByAsc(SysUserDept::getDeptId, SysUserDept::getUserId));
    }

    @Override
    public long countPostMembers(Integer tenantId, List<Integer> postIds) {
        return postIds.isEmpty() ? 0 : userDeptMapper.selectCount(new LambdaQueryWrapper<SysUserDept>()
                .eq(SysUserDept::getTenantId, tenantId).in(SysUserDept::getPostId, postIds));
    }

    @Override
    public List<UserNameDto> queryCandidatesByPostCode(Integer tenantId, String postCode) {
        return baseMapper.queryCandidatesByPostCode(tenantId, postCode);
    }

    @Override
    public Page<RoleUserDto> queryRoleMembers(
            Integer tenantId, RoleUserQuery query,
            boolean granted, long pageIndex, long pageSize) {
        Page<RoleUserDto> page =
                new Page<>(pageIndex, pageSize);
        page.setRecords(baseMapper.queryRoleMembers(page, tenantId, query, granted));
        return page;
    }

    @Override
    public long countMemberCandidates(Integer tenantId, List<Integer> userIds) {
        return userIds.isEmpty() ? 0 : lambdaQuery().eq(SysUser::getUserStatus, EnableStatus.ENABLE)
                .gt(SysUser::getUserType, AccountType.VIRTUAL).in(SysUser::getUserId, userIds)
                .exists("SELECT 1 FROM sys_tenant_user m WHERE m.user_id = sys_user.user_id AND m.tenant_id = {0} "
                        + "AND m.status = 1 AND m.leave_time IS NULL", tenantId).count();
    }

    @Override
    public Page<DeptUserDto> queryDeptMembers(Integer tenantId, DeptUserQuery query, boolean joined, long pageIndex, long pageSize) {
        Page<DeptUserDto> page = new Page<>(pageIndex, pageSize);
        return page.setRecords(baseMapper.queryDeptMembers(page, tenantId, query, joined));
    }

    @Override
    public List<UserNameDto> queryCandidatesByDeptCode(Integer tenantId, String deptCode) {
        return baseMapper.queryCandidatesByDeptCode(tenantId, deptCode);
    }

    @Override
    public void grantMemberRole(SysUserRole userRole) {
        userRoleMapper.grantMemberRole(userRole);
    }

    @Override
    public void removeMemberRoles(Integer tenantId, Integer roleId, List<Integer> userIds) {
        if (!userIds.isEmpty()) {
            userRoleMapper.removeMemberRoles(tenantId, roleId, userIds);
        }
    }

    @Override
    public void updateAccountProfile(SysUser account) {
        lambdaUpdate()
                .eq(SysUser::getUserId, account.getUserId())
                .set(SysUser::getUserName, account.getUserName())
                .set(SysUser::getUserSex, account.getUserSex())
                .set(SysUser::getUserPhone, account.getUserPhone())
                .set(SysUser::getUserEmail, account.getUserEmail())
                .set(SysUser::getUpdateBy, account.getUpdateBy())
                .set(SysUser::getUpdateTime, account.getUpdateTime())
                .update();
    }

    @Override
    public void updateAccountMfa(SysUser account) {
        lambdaUpdate()
                .eq(SysUser::getUserId, account.getUserId())
                .set(SysUser::getMfa, account.getMfa())
                .set(SysUser::getUpdateBy, account.getUpdateBy())
                .set(SysUser::getUpdateTime, account.getUpdateTime())
                .update();
    }

    @Override
    public void updateAccountAvatar(SysUser account) {
        lambdaUpdate().eq(SysUser::getUserId, account.getUserId())
                .set(SysUser::getUserAvatar, account.getUserAvatar())
                .set(SysUser::getUpdateBy, account.getUpdateBy())
                .set(SysUser::getUpdateTime, account.getUpdateTime())
                .update();
    }

    @Override
    public void deleteRoleMembers(Integer tenantId, List<Integer> roleIds) {
        if (!roleIds.isEmpty()) {
            userRoleMapper.deleteRoleMembers(tenantId, roleIds);
        }
    }

    @Override
    public void grantMemberRoles(Integer tenantId, Integer roleId, List<Integer> userIds, String operator,
                           Date operationTime) {
        if (!userIds.isEmpty()) {
            userRoleMapper.grantMemberRoles(tenantId, roleId, userIds, operator, operationTime);
        }
    }

    @Override
    public void addDeptMembers(Integer tenantId, Integer deptId, List<SysUserDept> memberships) {
        userDeptMapper.addDeptMembers(tenantId, deptId, memberships);
    }

    @Override
    public void updateMemberDeptLeader(Integer tenantId, Integer deptId, Integer userId, boolean leader) {
        userDeptMapper.update(null, new LambdaUpdateWrapper<SysUserDept>()
                .eq(SysUserDept::getTenantId, tenantId).eq(SysUserDept::getDeptId, deptId)
                .eq(SysUserDept::getUserId, userId).set(SysUserDept::getIsLeader, leader ? 1 : 0));
    }

    @Override
    public void removeDeptMembers(Integer tenantId, List<Integer> deptIds, List<Integer> userIds) {
        userDeptMapper.delete(new LambdaQueryWrapper<SysUserDept>().eq(SysUserDept::getTenantId, tenantId)
                .in(SysUserDept::getDeptId, deptIds).in(!userIds.isEmpty(), SysUserDept::getUserId, userIds));
    }

    @Override
    public void removeDeptPosts(Integer tenantId, Integer deptId, List<Integer> postIds) {
        userDeptMapper.delete(new LambdaQueryWrapper<SysUserDept>().eq(SysUserDept::getTenantId, tenantId)
                .eq(SysUserDept::getDeptId, deptId).in(SysUserDept::getPostId, postIds));
    }

    @Override
    public void preserveDeptMembers(Integer tenantId, Integer deptId, List<Integer> postIds) {
        userDeptMapper.preserveDeptMembers(tenantId, deptId, postIds);
    }

    private QueryWrapper<SysUser> memberListQuery(Integer tenantId, UserQuery query) {
        return new QueryWrapper<SysUser>().eq("u.is_delete", 0)
                .and(org.apache.commons.lang3.StringUtils.isNotBlank(query.getKeyword()), q -> q
                    .like("u.user_name", query.getKeyword()).or().like("u.user_account", query.getKeyword()))
                .eq(org.apache.commons.lang3.StringUtils.isNotBlank(query.getUserRank()), "m.user_rank", query.getUserRank())
                .eq(query.getMemberStatus() != null, "m.status", query.getMemberStatus())
                .exists(query.getDeptId() != null && query.getDeptId() > 0,
                    "SELECT 1 FROM sys_user_dept ud WHERE ud.user_id = u.user_id AND ud.tenant_id = {0} AND ud.dept_id = {1}", tenantId, query.getDeptId())
                .orderByAsc("u.user_id");
    }
}
