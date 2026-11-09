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
package com.cowave.hub.admin.domain.rbac.entity.dto;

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
public class DeptUserDto extends UserNameDto {

    /**
     * 租户内职级
     */
    private String userRank;

    /**
     * 关联岗位名称
     */
    private String postName;

    /**
     * 是否用户主部门
     */
    private Integer isPrimary;

    /**
     * 是否部门负责人
     */
    private Integer isLeader;

    /**
     * 账号状态
     */
    private EnableStatus userStatus;

    /**
     * 租户成员状态
     */
    private EnableStatus memberStatus;

    /**
     * 离开租户时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date leaveTime;

}
