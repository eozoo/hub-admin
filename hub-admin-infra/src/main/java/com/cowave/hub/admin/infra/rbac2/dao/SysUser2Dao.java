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
package com.cowave.hub.admin.infra.rbac2.dao;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cowave.hub.admin.domain.rbac2.entity.SysUserDept;
import com.cowave.hub.admin.infra.rbac2.mapper.SysUserDept2Mapper;

import com.cowave.zoo.tools.Collections;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.rbac2.entity.SysUser;
import com.cowave.hub.admin.domain.rbac2.entity.SysUserRole;
import com.cowave.hub.admin.domain.rbac2.entity.pto.UserNamePto;
import com.cowave.hub.admin.domain.rbac2.entity.vo.TenantManagerVo;
import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac2.enums.AccountType;
import com.cowave.hub.admin.domain.rbac2.repository.SysUserRepository;
import com.cowave.hub.admin.infra.rbac2.mapper.SysUser2Mapper;
import com.cowave.hub.admin.infra.rbac2.mapper.SysUserDiagram2Mapper;
import com.cowave.hub.admin.infra.rbac2.mapper.SysUserRole2Mapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class SysUser2Dao extends ServiceImpl<SysUser2Mapper, SysUser> implements SysUserRepository {
    private final SysUserDiagram2Mapper userDiagramMapper;
    private final SysUserRole2Mapper userRoleMapper;
    private final SysUserDept2Mapper userDeptMapper;

    @Override
    public SysUser queryById(Integer userId) {
        return getById(userId);
    }

    @Override
    public List<SysUser> queryByIds(List<Integer> userIds) {
        return userIds.isEmpty() ? List.of() : lambdaQuery()
                .select(SysUser::getUserId, SysUser::getUserName)
                .in(SysUser::getUserId, userIds).list();
    }

    @Override
    public SysUser queryByAccount(String userAccount) {
        return lambdaQuery()
                .eq(SysUser::getUserAccount, userAccount)
                .one();
    }

    @Override
    public SysUser queryByCode(Integer tenantId, String userCode) {
        return lambdaQuery().exists("SELECT 1 FROM sys_tenant_user m WHERE m.user_id = sys_user.user_id "
                        + "AND m.tenant_id = {0} AND m.user_code = {1} AND m.leave_time IS NULL", tenantId, userCode)
                .one();
    }

    @Override
    public boolean accountConflict(String userAccount) {
        return baseMapper.countByAccount(userAccount) > 0;
    }

    @Override
    public List<TenantManagerVo> queryManagerCandidates(String keyword) {
        List<SysUser> users = lambdaQuery()
                .select(SysUser::getUserId, SysUser::getUserAccount, SysUser::getUserName, SysUser::getUserStatus)
                .eq(SysUser::getUserStatus, EnableStatus.ENABLE)
                .gt(SysUser::getUserType, AccountType.VIRTUAL)
                .and(StringUtils.isNotBlank(keyword),
                        wrapper -> wrapper.like(SysUser::getUserAccount, keyword).or().like(SysUser::getUserName, keyword))
                .orderByAsc(SysUser::getUserAccount).last("limit 20").list();
        return Collections.copyToList(users, TenantManagerVo::fromUser);
    }

    @Override
    public List<String> queryParentNames(Integer tenantId, Integer userId) {
        return userDiagramMapper.selectParentNames(tenantId, userId);
    }

    @Override
    public List<UserNamePto> queryRecipients(
            Integer tenantId, boolean all, List<Integer> userIds, List<Integer> deptIds, List<Integer> roleIds) {
        return baseMapper.queryRecipients(tenantId, all, userIds, deptIds, roleIds, AccountType.VIRTUAL.getVal());
    }

    @Override
    public List<SysUser> queryContactsByIds(Integer tenantId, List<Integer> userIds) {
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
    public void grantRole(SysUserRole userRole) {
        userRoleMapper.grantRole(userRole);
    }

    @Override
    public void removeRoles(Integer tenantId, Integer roleId, List<Integer> userIds) {
        if (!userIds.isEmpty()) {
            userRoleMapper.removeRoles(tenantId, roleId, userIds);
        }
    }

    @Override
    public void updateProfile(SysUser user) {
        lambdaUpdate()
                .eq(SysUser::getUserId, user.getUserId())
                .set(SysUser::getUserName, user.getUserName())
                .set(SysUser::getUserSex, user.getUserSex())
                .set(SysUser::getUserPhone, user.getUserPhone())
                .set(SysUser::getUserEmail, user.getUserEmail())
                .set(SysUser::getUpdateBy, user.getUpdateBy())
                .set(SysUser::getUpdateTime, user.getUpdateTime())
                .update();
    }

    @Override
    public void updateMfa(SysUser user) {
        lambdaUpdate()
                .eq(SysUser::getUserId, user.getUserId())
                .set(SysUser::getMfa, user.getMfa())
                .set(SysUser::getUpdateBy, user.getUpdateBy())
                .set(SysUser::getUpdateTime, user.getUpdateTime())
                .update();
    }

    @Override
    public List<UserNamePto> queryUserOptions(Integer tenantId, List<Integer> userIds) {
        return userIds.isEmpty() ? List.of() : Collections.copyToList(lambdaQuery()
                .select(SysUser::getUserId, SysUser::getUserName, SysUser::getUserAccount, SysUser::getUserAvatar)
                .in(SysUser::getUserId, userIds)
                .exists("SELECT 1 FROM sys_tenant_user m WHERE m.user_id = sys_user.user_id AND m.tenant_id = {0}", tenantId)
                .list(), UserNamePto::fromUser);
    }

    @Override
    public List<UserNamePto> queryUserOptions(Integer tenantId) {
        return baseMapper.queryDirectoryUsers(tenantId);
    }

    @Override
    public List<SysUserDept> queryDeptMemberships(Integer tenantId) {
        return userDeptMapper.selectList(new LambdaQueryWrapper<SysUserDept>()
                .select(SysUserDept::getUserId, SysUserDept::getDeptId)
                .eq(SysUserDept::getTenantId, tenantId)
                .orderByAsc(SysUserDept::getDeptId, SysUserDept::getUserId));
    }


    @Override
    public void updateAvatar(SysUser user) {
        lambdaUpdate().eq(SysUser::getUserId, user.getUserId())
                .set(SysUser::getUserAvatar, user.getUserAvatar())
                .set(SysUser::getUpdateBy, user.getUpdateBy())
                .set(SysUser::getUpdateTime, user.getUpdateTime())
                .update();
    }

}
