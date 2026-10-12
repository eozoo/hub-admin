package com.cowave.hub.admin.domain.auth.remote;

import com.cowave.hub.admin.domain.auth.entity.SysAuthProvider;
import com.cowave.hub.admin.domain.auth.entity.bo.WechatUser;

/**
 * @author shanhuiming
 */
public interface WechatRemote {

    /**
     * 获取企微用户
     */
    WechatUser getUser(SysAuthProvider provider, String code);
}
