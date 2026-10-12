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
        // 编码冲突
        HttpAsserts.isFalse(tenantRepository.conflictByCode(tenant.getTenantCode()),
                BAD_REQUEST, "{admin.tenant.code.conflict}", tenant.getTenantCode());
        tenantRepository.save(tenant);
        tenantRepository.initializeTenant(tenant);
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
        userRepository.removeRoles(tenant.getTenantId(), roleId, userIds);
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

    private void joinMemberRole(SysTenant tenant, SysUser user, Integer roleId, String grantBy, Date grantedTime) {
        // 已经是租户成员且被停用
        SysTenantUser preMember = tenantRepository.queryMember(tenant.getTenantId(), user.getUserId());
        // 账号没有加入租户，或者加入过但已经离开
        boolean join = preMember == null || preMember.getLeaveTime() != null;
        HttpAsserts.isTrue(join || preMember.getStatus() == EnableStatus.ENABLE,
                BAD_REQUEST, "{admin.tenant.member.disabled}");
        SysTenantUser member = new SysTenantUser();
        member.setTenantId(tenant.getTenantId());
        member.setUserId(user.getUserId());
        member.setUserCode("u-" + user.getUserId());
        member.setJoinTime(grantedTime);
        member.setCreateBy(grantBy);
        member.setUpdateBy(member.getCreateBy());
        member.setCreateTime(grantedTime);
        member.setUpdateTime(member.getCreateTime());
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
