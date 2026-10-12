package com.cowave.hub.admin.domain.auth.remote;

import com.cowave.hub.admin.domain.auth.entity.SysAuthProvider;
import com.cowave.hub.admin.domain.auth.entity.bo.DingtalkUser;

/**
 * @author shanhuiming
 */
public interface DingtalkRemote {

    /**
     * 获取钉钉用户
     */
    DingtalkUser getUser(SysAuthProvider provider, String code);
}
