package com.cowave.hub.admin.domain.rbac2.entity.vo;

import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac2.entity.SysUser;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class TenantManagerVo {

    /**
     * 全局用户 ID
     */
    private Integer userId;

    /**
     * 全局账号
     */
    private String userAccount;

    /**
     * 用户名称
     */
    private String userName;

    /**
     * 账号状态
     */
    private EnableStatus userStatus;

    /**
     * 租户成员状态
     */
    private EnableStatus status;

    public static TenantManagerVo fromUser(SysUser user) {
        TenantManagerVo vo = new TenantManagerVo();
        vo.setUserId(user.getUserId());
        vo.setUserAccount(user.getUserAccount());
        vo.setUserName(user.getUserName());
        vo.setUserStatus(user.getUserStatus());
        return vo;
    }
}
