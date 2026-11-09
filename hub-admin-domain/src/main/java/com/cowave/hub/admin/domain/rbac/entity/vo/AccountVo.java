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
package com.cowave.hub.admin.domain.rbac.entity.vo;

import com.cowave.hub.admin.domain.rbac.enums.AccountType;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import lombok.Getter;
import lombok.Setter;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.zoo.tools.Converts;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AccountVo {

    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 用户账号
     */
    private String userAccount;

    /**
     * 用户名称
     */
    private String userName;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 用户花名
     */
    private String userNick;

    /**
     * 用户性别
     */
    private Integer userSex;

    /**
     * 用户电话
     */
    private String userPhone;

    /**
     * 用户邮箱
     */
    private String userEmail;

    /**
     * 个性签名
     */
    private String userSign;

    /**
     * 账号类型
     */
    private AccountType userType;

    /**
     * 账号状态
     */
    private EnableStatus userStatus;

    /**
     * 账号备注
     */
    private String remark;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    public static AccountVo fromUser(SysUser user) {
        return Converts.copyProperties(user, AccountVo.class);
    }
}
