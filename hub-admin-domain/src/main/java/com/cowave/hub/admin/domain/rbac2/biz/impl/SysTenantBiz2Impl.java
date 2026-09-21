package com.cowave.hub.admin.domain.rbac2.biz.impl;

import com.cowave.hub.admin.domain.rbac2.repository.SysRoleRepository;
import com.cowave.hub.admin.domain.rbac2.repository.SysUserRepository;
import com.cowave.hub.admin.domain.rbac2.biz.SysTenantBiz;
import com.cowave.hub.admin.domain.rbac2.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac2.entity.SysTenantUser;
import com.cowave.hub.admin.domain.rbac2.entity.SysUser;
import com.cowave.hub.admin.domain.rbac2.entity.SysUserRole;
import com.cowave.hub.admin.domain.rbac2.enums.RoleGrant;
import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac2.enums.TenantType;
import com.cowave.hub.admin.domain.rbac2.repository.SysTenantRepository;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class SysTenantBiz2Impl implements SysTenantBiz {
    private final SysRoleRepository roleRepository;
    private final SysUserRepository userRepository;
    private final SysTenantRepository tenantRepository;

    @Override
    public void create(SysTenant tenant) {
        // 类型允许新增
        HttpAsserts.isTrue(tenant.getTenantType() == TenantType.NORMAL
                        || tenant.getTenantType() == TenantType.TRIAL,
                BAD_REQUEST, "{admin.tenant.type.reserved}");
        // 检测编码冲突
        boolean codeConflict = tenantRepository.conflictByCode(tenant.getTenantCode());
        HttpAsserts.isFalse(codeConflict,
                BAD_REQUEST, "{admin.tenant.code.conflict}", tenant.getTenantCode());
        tenantRepository.save(tenant);
        tenantRepository.initializeTenant(tenant);
    }

    @Override
    public void update(SysTenant tenant) {
        SysTenant preTenant = tenantRepository.getById(tenant.getTenantId());
        HttpAsserts.notNull(preTenant, BAD_REQUEST, "{admin.tenant.not.exist}");
        // 系统租户不允许修改
        HttpAsserts.notEquals(preTenant.getTenantType(), TenantType.SYSTEM,
                BAD_REQUEST, "{admin.tenant.system.protected}");
        // 公共租户不允许设置到期时间
        HttpAsserts.isTrue(preTenant.getTenantType() != TenantType.PUBLIC
                        || tenant.getExpireTime() == null,
                BAD_REQUEST, "{admin.tenant.public.permanent}");
        // 租户类型不允许修改
        HttpAsserts.equals(preTenant.getTenantType(), tenant.getTenantType(),
                BAD_REQUEST, "{admin.tenant.type.immutable}");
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
    public void grantTenantManager(SysTenant tenant, SysUser user, String grantBy, Date grantedTime) {
        // 系统租户不允许修改
        HttpAsserts.notEquals(tenant.getTenantType(), TenantType.SYSTEM,
                BAD_REQUEST, "{admin.tenant.system.protected}");
        // 用户账号停用
        HttpAsserts.equals(user.getUserStatus(), EnableStatus.ENABLE,
                BAD_REQUEST, "{admin.user.account.disable}", user.getUserAccount());
        // 管理员角色
        Integer roleId = roleRepository.queryManagerRoleId(tenant.getTenantId());
        HttpAsserts.notNull(roleId, BAD_REQUEST, "{admin.tenant.manager.role.missing}");
        joinMemberRole(tenant, user, roleId, grantBy, grantedTime);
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
    public void removeManagers(SysTenant tenant, List<Integer> userIds) {
        // 系统租户不允许修改
        HttpAsserts.notEquals(tenant.getTenantType(), TenantType.SYSTEM,
                BAD_REQUEST, "{admin.tenant.system.protected}");
        Integer roleId = roleRepository.queryManagerRoleId(tenant.getTenantId());
        HttpAsserts.notNull(roleId, BAD_REQUEST, "{admin.tenant.manager.role.missing}");
        userRepository.removeRoles(tenant.getTenantId(), roleId, userIds);
    }

    @Override
    public void createMember(SysTenantUser member) {
        tenantRepository.createMember(member);
        int affectedRows = tenantRepository.incrementUserCount(member.getTenantId());
        HttpAsserts.equals(affectedRows, 1, BAD_REQUEST, "{admin.tenant.limit.reached}");
    }

    private void joinMemberRole(SysTenant tenant, SysUser user, Integer roleId, String grantBy, Date grantedTime) {
        // 已经是租户成员且被停用
        SysTenantUser existing = tenantRepository.queryMember(tenant.getTenantId(), user.getUserId());
        HttpAsserts.isTrue(existing == null || existing.getLeaveTime() != null
                        || existing.getStatus() == EnableStatus.ENABLE,
                BAD_REQUEST, "{admin.tenant.member.disabled}");
        // 账号没有加入租户，或者加入过但已经离开
        boolean join = existing == null || existing.getLeaveTime() != null;
        SysTenantUser member = new SysTenantUser();
        member.setTenantId(tenant.getTenantId());
        member.setUserId(user.getUserId());
        member.setUserType(tenant.getTenantType() == TenantType.PUBLIC ? "external" : "employee");
        member.setUserCode("u-" + user.getUserId());
        member.setDisplayName(user.getUserName());
        member.setCreateBy(grantBy);
        if (join) {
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
        userRepository.grantRole(userRole);
    }
}
