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
package com.cowave.hub.admin.domain.auth.entity.vo;

import com.cowave.hub.admin.domain.auth.entity.SysAuthIdentity;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class OAuthUserVo {

    /**
     * 身份ID
     */
    private Long id;

    /**
     * 本地账号ID
     */
    private Integer userId;

    /**
     * 身份标识
     */
    private String externalSubject;

    /**
     * 身份头像
     */
    private String userAvatar;

    /**
     * 身份账号
     */
    private String userAccount;

    /**
     * 身份名称
     */
    private String userName;

    /**
     * 邮箱
     */
    private String userEmail;

    /**
     * 身份状态
     */
    private EnableStatus authStatus;

    /**
     * 最近登录时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date lastLoginTime;

    /**
     * 最近同步时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date lastSyncTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    public static OAuthUserVo from(SysAuthIdentity identity) {
        OAuthUserVo vo = new OAuthUserVo();
        vo.setId(identity.getId());
        vo.setUserId(identity.getUserId());
        vo.setExternalSubject(identity.getExternalSubject());
        vo.setUserAvatar(identity.getUserAvatar());
        vo.setUserAccount(identity.getUserAccount());
        vo.setUserName(identity.getUserName());
        vo.setUserEmail(identity.getUserEmail());
        vo.setAuthStatus(identity.getAuthStatus());
        vo.setLastLoginTime(identity.getLastLoginTime());
        vo.setLastSyncTime(identity.getLastSyncTime());
        vo.setCreateTime(identity.getCreateTime());
        vo.setUpdateTime(identity.getUpdateTime());
        return vo;
    }
}
