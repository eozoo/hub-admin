package com.cowave.hub.admin.domain.rbac2.biz;

import com.cowave.hub.admin.domain.rbac2.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac2.entity.SysTenantUser;
import com.cowave.hub.admin.domain.rbac2.entity.SysUser;
import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysTenantBiz {

    /**
     * 创建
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
     * 授予账号租户管理员
     */
    void grantTenantManager(SysTenant tenant, SysUser user, String operator, Date grantedTime);

    /**
     * 加入公共租户并授予访客角色
     */
    void grantPublicVisitor(SysUser user, String grantBy, Date grantedTime);

    /**
     * 批量撤销管理员角色
     */
    void removeManagers(SysTenant tenant, List<Integer> userIds);

    /**
     * 创建租户成员关系
     */
    void createMember(SysTenantUser member);
}
