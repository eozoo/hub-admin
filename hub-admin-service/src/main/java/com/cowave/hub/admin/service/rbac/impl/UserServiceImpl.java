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
package com.cowave.hub.admin.service.rbac.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.auth.biz.UserTokenBiz;
import com.cowave.hub.admin.domain.rbac.enums.AccountType;
import com.cowave.hub.admin.domain.rbac.biz.TenantBiz;
import com.cowave.hub.admin.domain.rbac.biz.UserBiz;
import com.cowave.hub.admin.domain.rbac.entity.SysRole;
import com.cowave.hub.admin.domain.rbac.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac.entity.SysTenantUser;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.entity.command.UserMemberJoin;
import com.cowave.hub.admin.domain.rbac.entity.command.UserPostUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.UserRoleUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.UserStatusUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.UserUpdate;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserNameDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserDto;
import com.cowave.hub.admin.domain.rbac.entity.query.RoleQuery;
import com.cowave.hub.admin.domain.rbac.entity.query.UserQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.UserDiagramVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.UserDirectoryVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.UserExportVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.UserInfoVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.UserReportingOptionsVo;
import com.cowave.hub.admin.domain.rbac.repository.facade.DeptRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.repository.facade.RoleRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.repository.facade.TenantRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.repository.facade.UserRepositoryFacade;
import com.cowave.hub.admin.service.rbac.UserService;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

import static com.cowave.zoo.http.client.constants.HttpCode.*;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserTokenBiz tokenPermissionBiz;
    private final UserBiz userBiz;
    private final RoleRepositoryFacade roleRepositoryFacade;
    private final TenantBiz tenantBiz;
    private final UserRepositoryFacade userRepositoryFacade;
    private final TenantRepositoryFacade tenantRepositoryFacade;
    private final DeptRepositoryFacade deptRepositoryFacade;

    @Override
    public Page<UserDto> list(UserQuery query, long pageIndex, long pageSize) {
        Integer tenantId = Access.tenantId();
        return userRepositoryFacade.queryMemberList(tenantId, query, pageIndex, pageSize);
    }

    @Override
    public UserInfoVo info(Integer userId) {
        Integer tenantId = Access.tenantId();
        UserDto user = userRepositoryFacade.queryMemberInfo(tenantId, userId);
        if (user == null) {
            return null;
        }
        UserInfoVo info = UserInfoVo.fromUser(user);
        info.setDeptPosts(userRepositoryFacade.queryMemberPosts(tenantId, userId));
        info.setRoleIds(userRepositoryFacade.queryMemberRoleIds(tenantId, userId));
        info.setParentIds(userRepositoryFacade.queryMemberParentIds(tenantId, userId));
        info.setParentOptions(userRepositoryFacade.queryMemberNameOptions(tenantId, info.getParentIds()));
        return info;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(UserUpdate userUpdate) {
        SysTenantUser member = userUpdate.newMember();
        member.setTenantId(Access.tenantId());
        member.setUpdateBy(Access.userAccount());
        member.setUpdateTime(Access.accessTime());
        userBiz.updateMember(member, userUpdate.getParentIds());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateStatus(UserStatusUpdate statusUpdate) {
        SysTenantUser member = new SysTenantUser();
        member.setTenantId(Access.tenantId());
        member.setUserId(statusUpdate.getUserId());
        member.setStatus(statusUpdate.getStatus());
        member.setUpdateBy(Access.userAccount());
        member.setUpdateTime(Access.accessTime());
        tenantBiz.updateMemberStatus(tenantRepositoryFacade.queryById(member.getTenantId()), member);
        tokenPermissionBiz.markAffectedTokens(member.getTenantId(), List.of(member.getUserId()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updatePost(UserPostUpdate postUpdate) {
        userBiz.updateMemberPost(Access.tenantId(), postUpdate);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateRole(UserRoleUpdate roleUpdate) {
        userBiz.updateMemberRole(Access.tenantId(), roleUpdate, Access.userAccount(), Access.accessTime());
        tokenPermissionBiz.markAffectedTokens(Access.tenantId(), List.of(roleUpdate.getUserId()));
    }

    @Override
    public List<SysRole> roleOptions() {
        return roleRepositoryFacade.queryList(Access.tenantId(), new RoleQuery());
    }

    @Override
    public UserReportingOptionsVo reportingOptions() {
        Integer tenantId = Access.tenantId();
        UserReportingOptionsVo options = new UserReportingOptionsVo();
        options.setUsers(userRepositoryFacade.queryMemberNameOptions(tenantId));
        options.setRelations(userRepositoryFacade.queryMemberDiagram(tenantId));
        return options;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void joinMember(UserMemberJoin memberJoin) {
        List<SysUser> users = userRepositoryFacade.queryAccountsByIds(List.copyOf(memberJoin.getUserIds()));
        HttpAsserts.equals(memberJoin.getUserIds().size(), users.size(), BAD_REQUEST, "{admin.user.members.invalid}");
        SysTenant tenant = tenantRepositoryFacade.queryById(Access.tenantId());
        tenantBiz.joinMember(tenant, users, Access.userAccount(), Access.accessTime());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void removeMember(List<Integer> userIds) {
        tenantBiz.removeMember(tenantRepositoryFacade.queryById(Access.tenantId()), userIds, Access.userAccount(), Access.accessTime());
        tokenPermissionBiz.markAffectedTokens(Access.tenantId(), userIds);
    }

    @Override
    public List<UserNameDto> memberOptions(String keyword) {
        return userRepositoryFacade.queryMemberOptions(Access.tenantId(), keyword);
    }

    @Override
    public UserDiagramVo queryDiagram() {
        Integer tenantId = Access.tenantId();
        return UserDiagramVo.fromUsers(userRepositoryFacade.queryMemberNameOptions(tenantId), userRepositoryFacade.queryMemberDiagram(tenantId),
                tenantRepositoryFacade.queryById(tenantId).getTenantName());
    }

    @Override
    public List<UserExportVo> export(UserQuery query) {
        Integer tenantId = Access.tenantId();
        return Collections.copyToList(userRepositoryFacade.queryMemberList(tenantId, query), UserExportVo::fromUser);
    }

    @Override
    public List<UserDirectoryVo> directory() {
        Integer tenantId = Access.tenantId();
        return UserDirectoryVo.fromUsers(deptRepositoryFacade.queryDeptOptions(tenantId),
                deptRepositoryFacade.queryDeptParents(tenantId),
                userRepositoryFacade.queryMemberNameOptions(tenantId),
                userRepositoryFacade.queryMemberDepts(tenantId), tenantId,
                tenantRepositoryFacade.queryById(tenantId).getTenantName());
    }

    @Override
    public boolean validMembers(Integer tenantId, Set<String> userAccounts) {
        return userRepositoryFacade.queryEnabledMembersByAccounts(tenantId, List.copyOf(userAccounts)).stream().filter(
                member -> member.getUserType() != AccountType.VIRTUAL).count() == userAccounts.size();
    }
}
