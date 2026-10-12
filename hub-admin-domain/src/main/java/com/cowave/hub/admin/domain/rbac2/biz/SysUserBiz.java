package com.cowave.hub.admin.domain.rbac2.biz;

import com.cowave.hub.admin.domain.rbac2.entity.SysUser;
import com.cowave.hub.admin.domain.rbac2.entity.SysUserRole;

/**
 * @author shanhuiming
 */
public interface SysUserBiz {

    /**
     * 创建账号
     */
    void createUser(SysUser user);

    /**
     * 授予租户角色
     */
    void grantRole(SysUserRole userRole);

    /**
     * 更新用户个人资料
     */
    void updateProfile(SysUser user);

    /**
     * 更新用户MFA密钥，空表示关闭
     */
    void updateMfa(SysUser user);

    /**
     * 更新用户头像
     */
    void updateAvatar(SysUser user);

}
