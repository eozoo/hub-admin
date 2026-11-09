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

import com.cowave.hub.admin.domain.rbac.entity.SysUserDept;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserNameDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserDto;
import com.cowave.zoo.tools.Converts;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class UserInfoVo extends UserDto {

    /**
     * 部门岗位任职
     */
    private List<SysUserDept> deptPosts = new ArrayList<>();

    /**
     * 直属汇报对象id
     */
    private List<Integer> parentIds = new ArrayList<>();

    /**
     * 角色id
     */
    private List<Integer> roleIds = new ArrayList<>();

    /**
     * 已选汇报对象名称与头像
     */
    private List<UserNameDto> parentOptions = new ArrayList<>();

    public static UserInfoVo fromUser(UserDto user) {
        return Converts.copyProperties(user, UserInfoVo.class);
    }
}
