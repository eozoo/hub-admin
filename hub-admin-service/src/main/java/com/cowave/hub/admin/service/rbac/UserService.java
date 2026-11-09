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
package com.cowave.hub.admin.service.rbac;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.rbac.entity.SysRole;
import com.cowave.hub.admin.domain.rbac.entity.command.UserMemberJoin;
import com.cowave.hub.admin.domain.rbac.entity.command.UserPostUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.UserRoleUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.UserStatusUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.UserUpdate;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserNameDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserDto;
import com.cowave.hub.admin.domain.rbac.entity.query.UserQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.UserDiagramVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.UserDirectoryVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.UserExportVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.UserInfoVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.UserReportingOptionsVo;

import java.util.List;
import java.util.Set;

/**
 * @author shanhuiming
 */
public interface UserService {

    /**
     * 列表
     */
    Page<UserDto> list(UserQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    UserInfoVo info(Integer userId);

    /**
     * 修改
     */
    void update(UserUpdate userUpdate);

    /**
     * 修改状态
     */
    void updateStatus(UserStatusUpdate statusUpdate);

    /**
     * 修改岗位
     */
    void updatePost(UserPostUpdate postUpdate);

    /**
     * 修改角色授权
     */
    void updateRole(UserRoleUpdate roleUpdate);

    /**
     * 角色授权选项
     */
    List<SysRole> roleOptions();

    /**
     * 汇报对象选项
     */
    UserReportingOptionsVo reportingOptions();

    /**
     * 加入成员
     */
    void joinMember(UserMemberJoin memberJoin);

    /**
     * 移除成员
     */
    void removeMember(List<Integer> userIds);

    /**
     * 成员选项（未加入）
     */
    List<UserNameDto> memberOptions(String keyword);

    /**
     * 组织架构
     */
    UserDiagramVo queryDiagram();

    /**
     * 导出
     */
    List<UserExportVo> export(UserQuery query);

    /**
     * 通讯录
     */
    List<UserDirectoryVo> directory();

    /**
     * 校验有效成员
     */
    boolean validMembers(Integer tenantId, Set<String> userAccounts);
}
