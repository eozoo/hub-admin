package com.cowave.hub.admin.domain.rbac2.entity.pto;

import com.cowave.hub.admin.domain.rbac2.entity.SysUser;

import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class UserNamePto {

    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 用户名称
     */
    private String userName;

    /**
     * 用户账号
     */
    private String userAccount;

    /**
     * 用户头像
     */
    private String userAvatar;

    public static UserNamePto fromUser(SysUser user) {
        UserNamePto pto = new UserNamePto();
        pto.setUserId(user.getUserId());
        pto.setUserName(user.getUserName());
        pto.setUserAccount(user.getUserAccount());
        pto.setUserAvatar(user.getUserAvatar());
        return pto;
    }

}
