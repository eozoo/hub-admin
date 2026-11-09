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
package com.cowave.hub.admin.domain.rbac.biz.impl;

import com.cowave.hub.admin.domain.rbac.biz.TenantBiz;
import com.cowave.hub.admin.domain.rbac.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac.entity.SysTenantUser;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.entity.SysUserRole;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac.enums.AccountType;
import com.cowave.hub.admin.domain.rbac.enums.RoleGrant;
import com.cowave.hub.admin.domain.rbac.enums.TenantType;
import com.cowave.hub.admin.domain.rbac.repository.RoleRepository;
import com.cowave.hub.admin.domain.rbac.repository.TenantRepository;
import com.cowave.hub.admin.domain.rbac.repository.UserRepository;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.framework.access.operation.OperationContext;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.cowave.hub.admin.domain.AdminRedisKeys.*;
import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class TenantBizImpl implements TenantBiz {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;

    @Override
    public void create(SysTenant tenant) {
        // 类型允许新增
        HttpAsserts.isTrue(tenant.getTenantType() == TenantType.NORMAL
                        || tenant.getTenantType() == TenantType.TRIAL,
                BAD_REQUEST, "{admin.tenant.type.reserved}");
        // 编码冲突
        HttpAsserts.isFalse(tenantRepository.conflictByCode(tenant.getTenantCode()),
                BAD_REQUEST, "{admin.tenant.code.conflict}", tenant.getTenantCode());
        tenantRepository.save(tenant);
        tenantRepository.initializeTenant(tenant, "管理员");
    }

    @Override
    public void update(SysTenant tenant) {
        // 系统租户不允许修改
        HttpAsserts.notEquals(tenant.getTenantType(), TenantType.SYSTEM,
                BAD_REQUEST, "{admin.tenant.system.protected}");
        // 公共租户不允许设置到期时间
        HttpAsserts.isTrue(tenant.getTenantType() != TenantType.PUBLIC
                        || tenant.getExpireTime() == null,
                BAD_REQUEST, "{admin.tenant.public.permanent}");
        // 公共租户始终不限人数，统一保存为0
        if (tenant.getTenantType() == TenantType.PUBLIC) {
            tenant.setUserLimit(0);
        }
        boolean tenantUpdated = tenantRepository.updateTenant(tenant);
        HttpAsserts.isTrue(tenantUpdated, BAD_REQUEST, "{admin.tenant.limit.below.count}");
    }

    @Override
    public void updateStatus(SysTenant tenant, EnableStatus status) {
        // 系统租户不允许修改
        HttpAsserts.notEquals(tenant.getTenantType(), TenantType.SYSTEM,
                BAD_REQUEST, "{admin.tenant.system.protected}");
        // 公共租户不允许停用
        HttpAsserts.isTrue(tenant.getTenantType() != TenantType.PUBLIC
                        || status == EnableStatus.ENABLE,
                BAD_REQUEST, "{admin.tenant.public.permanent}");
        tenantRepository.updateTenantStatus(tenant, status);
    }

    @Override
    public void grantManager(SysTenant tenant, SysUser user, String grantBy, Date grantedTime) {
        // 系统租户不允许修改
        HttpAsserts.notEquals(tenant.getTenantType(), TenantType.SYSTEM,
                BAD_REQUEST, "{admin.tenant.system.protected}");
        // 虚拟账号不参与租户管理员授权，不能通过直接提交用户 id 绕过候选范围。
        HttpAsserts.notEquals(AccountType.VIRTUAL, user.getUserType(), BAD_REQUEST, "{admin.user.members.invalid}");
        // 用户账号停用
        HttpAsserts.equals(user.getUserStatus(), EnableStatus.ENABLE,
                BAD_REQUEST, "{admin.user.account.disable}", user.getUserAccount());
        // 管理员角色
        Integer roleId = roleRepository.queryManagerRoleId(tenant.getTenantId());
        HttpAsserts.notNull(roleId, BAD_REQUEST, "{admin.tenant.manager.role.missing}");
        joinMemberRole(tenant, user, roleId, grantBy, grantedTime);
    }

    @Override
    public void removeManager(SysTenant tenant, List<Integer> userIds) {
        // 系统租户不允许修改
        HttpAsserts.notEquals(tenant.getTenantType(), TenantType.SYSTEM,
                BAD_REQUEST, "{admin.tenant.system.protected}");
        Integer roleId = roleRepository.queryManagerRoleId(tenant.getTenantId());
        HttpAsserts.notNull(roleId, BAD_REQUEST, "{admin.tenant.manager.role.missing}");
        userRepository.removeMemberRoles(tenant.getTenantId(), roleId, userIds);
    }

    @CacheEvict(value = {USER_DIAGRAM, DEPT_USER_DIAGRAM}, key = "#tenant.tenantId")
    @Override
    public void joinMember(SysTenant tenant, List<SysUser> users, String operator, Date operationTime) {
        HttpAsserts.equals(EnableStatus.ENABLE, tenant.getStatus(), BAD_REQUEST, "{admin.tenant.user.invalid}");
        for (SysUser user : users) {
            HttpAsserts.isTrue(user.getUserType() != AccountType.VIRTUAL
                    && user.getUserStatus() == EnableStatus.ENABLE, BAD_REQUEST, "{admin.dept.members.invalid}");
            SysTenantUser member = new SysTenantUser();
            member.setTenantId(tenant.getTenantId());
            member.setUserId(user.getUserId());
            member.setUserCode("u-" + user.getUserId());
            member.setJoinTime(operationTime);
            member.setCreateBy(operator);
            int joined = tenantRepository.joinMember(member);
            if (joined > 0) {
                int counted = tenantRepository.incrementUserCount(tenant.getTenantId());
                HttpAsserts.equals(1, counted, BAD_REQUEST, "{admin.tenant.limit.reached}");
            }
        }
    }

    @CacheEvict(value = {USER_DIAGRAM, DEPT_USER_DIAGRAM}, key = "#tenant.tenantId")
    @Override
    public void removeMember(SysTenant tenant, List<Integer> userIds, String operator, Date operationTime) {
        HttpAsserts.notEquals(TenantType.PUBLIC, tenant.getTenantType(), BAD_REQUEST, "{admin.user.public.member}");
        for (SysUser user : userRepository.queryAccountsByIds(userIds)) {
            HttpAsserts.isFalse("sysAdmin".equals(user.getUserAccount()), BAD_REQUEST, "{admin.user.protected}");
            HttpAsserts.notEquals(operator, user.getUserAccount(), BAD_REQUEST, "{admin.user.forbid.self.delete}");
        }
        if (!userIds.isEmpty()) {
            leaveMembers(tenant.getTenantId(), userIds, operator, operationTime);
        }
    }

    @Override
    public void updateMemberStatus(SysTenant tenant, SysTenantUser member) {
        HttpAsserts.isFalse(tenant.getTenantType() == TenantType.PUBLIC && member.getStatus() == EnableStatus.DISABLE,
                BAD_REQUEST, "{admin.user.public.member}");
        SysTenantUser preMember = tenantRepository.queryMember(member.getTenantId(), member.getUserId());
        if (preMember == null || preMember.getLeaveTime() != null) {
            return;
        }
        SysUser user = userRepository.queryAccountById(member.getUserId());
        HttpAsserts.isFalse("sysAdmin".equals(user.getUserAccount()), BAD_REQUEST, "{admin.user.protected}");
        HttpAsserts.isFalse(member.getStatus() == EnableStatus.DISABLE && Objects.equals(user.getUserAccount(), member.getUpdateBy()),
                BAD_REQUEST, "{admin.user.self.disable}");
        OperationContext.prepareContent(preMember);
        tenantRepository.updateMemberStatus(member);
    }

    @Override
    public void grantPublicVisitor(SysUser user, String grantBy, Date grantedTime) {
        SysTenant tenant = tenantRepository.queryPublicTenant();
        HttpAsserts.notNull(tenant, BAD_REQUEST, "{admin.tenant.public.missing}");
        Integer roleId = roleRepository.queryVisitorRoleId(tenant.getTenantId());
        HttpAsserts.notNull(roleId, BAD_REQUEST, "{admin.tenant.visitor.missing}");
        joinMemberRole(tenant, user, roleId, grantBy, grantedTime);
    }

    @Override
    public void createMember(SysTenantUser member) {
        tenantRepository.createMember(member);
        int affectedRows = tenantRepository.incrementUserCount(member.getTenantId());
        HttpAsserts.equals(affectedRows, 1, BAD_REQUEST, "{admin.tenant.limit.reached}");
    }

    @CacheEvict(value = {USER_DIAGRAM, DEPT_USER_DIAGRAM}, allEntries = true)
    @Override
    public void removeAccountMembers(List<Integer> userIds, String operator, Date operationTime) {
        Map<Integer, List<Integer>> members = new LinkedHashMap<>();
        for (SysTenantUser member : tenantRepository.queryUserMemberships(userIds)) {
            if (member.getLeaveTime() == null) {
                members.computeIfAbsent(member.getTenantId(), id -> new ArrayList<>()).add(member.getUserId());
            }
        }
        for (Map.Entry<Integer, List<Integer>> entry : members.entrySet()) {
            leaveMembers(entry.getKey(), entry.getValue(), operator, operationTime);
        }
    }

    private void leaveMembers(Integer tenantId, List<Integer> userIds, String operator, Date operationTime) {
        // 离开只计数一次，并清理本租户角色、任职及汇报引用，重新加入不会恢复旧授权。
        int left = tenantRepository.leaveMembers(tenantId, userIds, operator, operationTime);
        if (left > 0) {
            tenantRepository.decrementUserCount(tenantId, left);
            userRepository.deleteMemberRoles(tenantId, userIds);
            userRepository.deleteMemberPosts(tenantId, userIds);
            userRepository.deleteMemberRelations(tenantId, userIds);
        }
    }

    private void joinMemberRole(SysTenant tenant, SysUser user, Integer roleId, String grantBy, Date grantedTime) {
        // 已经是租户成员且被停用
        SysTenantUser preMember = tenantRepository.queryMember(tenant.getTenantId(), user.getUserId());
        // 账号没有加入租户，或者加入过但已经离开
        boolean join = preMember == null || preMember.getLeaveTime() != null;
        HttpAsserts.isTrue(join || preMember.getStatus() == EnableStatus.ENABLE,
                BAD_REQUEST, "{admin.tenant.member.disabled}");
        if (join) {
            SysTenantUser member = new SysTenantUser();
            member.setTenantId(tenant.getTenantId());
            member.setUserId(user.getUserId());
            member.setUserCode("u-" + user.getUserId());
            member.setJoinTime(grantedTime);
            member.setCreateBy(grantBy);
            int joinedMembers = tenantRepository.joinMember(member);
            if (joinedMembers > 0) {
                int affectedRows = tenantRepository.incrementUserCount(tenant.getTenantId());
                HttpAsserts.equals(affectedRows, 1, BAD_REQUEST, "{admin.tenant.limit.reached}");
            }
        }
        SysUserRole userRole = new SysUserRole();
        userRole.setTenantId(tenant.getTenantId());
        userRole.setUserId(user.getUserId());
        userRole.setRoleId(roleId);
        userRole.setGrantType(RoleGrant.DIRECT);
        userRole.setGrantedBy(grantBy);
        userRole.setGrantedTime(grantedTime);
        userRepository.grantMemberRole(userRole);
    }
}
