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
package com.cowave.hub.admin.rpc.proto.entity.auth;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
@Data
public class UserProfile {

    /**
     * 租户标识
     */
    private String tenantId;

    /**
     * 租户名称
     */
    private String tenantName;

    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 用户编码
     */
    private String userCode;

    /**
     * 账号类型
     */
    private String userType;

    /**
     * 用户名称
     */
    private String userName;

    /**
     * 用户账号
     */
    private String userAccount;

    /**
     * 性别
     */
    private String userSex;

    /**
     * 用户头像地址
     */
    private String avatar;

    /**
     * 旧版多因素认证字段
     */
    private String mfa;

    /**
     * 手机号
     */
    private String userPhone;

    /**
     * 邮箱
     */
    private String userEmail;

    /**
     * 所属部门及任职名称
     */
    private List<String> depts = new ArrayList<>();

    /**
     * 角色名称
     */
    private List<String> roles = new ArrayList<>();

    /**
     * 汇报对象名称
     */
    private List<String> parents = new ArrayList<>();

    /**
     * 账号创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
}
