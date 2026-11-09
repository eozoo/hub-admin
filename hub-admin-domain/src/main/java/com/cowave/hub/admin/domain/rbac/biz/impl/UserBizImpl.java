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
package com.cowave.hub.admin.domain.rbac.biz.impl;

import com.cowave.hub.admin.domain.rbac.biz.UserBiz;
import com.cowave.hub.admin.domain.sys.entity.bo.OperationChangeBo;
import com.cowave.hub.admin.domain.rbac.entity.SysDeptPost;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptPostNameDto;
import com.cowave.hub.admin.domain.rbac.entity.SysRole;
import com.cowave.hub.admin.domain.rbac.entity.SysTenantUser;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.entity.SysUserDept;
import com.cowave.hub.admin.domain.rbac.entity.SysUserDiagram;
import com.cowave.hub.admin.domain.rbac.entity.SysUserRole;
import com.cowave.hub.admin.domain.rbac.entity.command.UserDeptAssign;
import com.cowave.hub.admin.domain.rbac.entity.command.UserPostUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.UserRoleUpdate;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac.enums.RoleGrant;
import com.cowave.hub.admin.domain.rbac.repository.DeptRepository;
import com.cowave.hub.admin.domain.rbac.repository.RoleRepository;
import com.cowave.hub.admin.domain.rbac.repository.TenantRepository;
import com.cowave.hub.admin.domain.rbac.repository.UserRepository;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import com.cowave.zoo.framework.access.operation.OperationContext;

import static com.cowave.hub.admin.domain.AdminRedisKeys.*;
import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@RequiredArgsConstructor
@Component
public class UserBizImpl implements UserBiz {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DeptRepository deptRepository;
    private final TenantRepository tenantRepository;

    @CacheEvict(value = {USER_DIAGRAM, DEPT_USER_DIAGRAM}, key = "#member.tenantId")
    @Override
    public void updateMember(SysTenantUser member, Set<Integer> parentIds) {
        HttpAsserts.isFalse(parentIds.contains(member.getUserId()), BAD_REQUEST, "{admin.user.tree.cycle}");
        Integer tenantId = member.getTenantId();
        SysTenantUser preMember = tenantRepository.queryMember(tenantId, member.getUserId());
        if (preMember == null || preMember.getLeaveTime() != null) {
            return;
        }
        SysUser account = userRepository.queryAccountById(member.getUserId());
        HttpAsserts.isFalse("sysAdmin".equals(account.getUserAccount()), BAD_REQUEST, "{admin.user.protected}");
        // 汇报对象必须是本租户有效人员；修改关系不能形成多上级闭环。
        Set<Integer> preParents = new HashSet<>();
        if (!parentIds.isEmpty()) {
            Map<Integer, List<Integer>> children = new HashMap<>();
            for (SysUserDiagram relation : userRepository.queryMemberDiagram(tenantId)) {
                children.computeIfAbsent(relation.getParentId(), id -> new ArrayList<>()).add(relation.getUserId());
                if (member.getUserId().equals(relation.getUserId())) {
                    preParents.add(relation.getParentId());
                }
            }
            List<Integer> addedParents = Collections.filterCopyToList(parentIds, id -> id, id -> !preParents.contains(id));
            HttpAsserts.equals((long) addedParents.size(), userRepository.countMemberCandidates(tenantId, addedParents),
                    BAD_REQUEST, "{admin.user.parents.invalid}");
            Deque<Integer> queue = new ArrayDeque<>(children.getOrDefault(member.getUserId(), List.of()));
            Set<Integer> visited = new HashSet<>();
            while (!queue.isEmpty()) {
                Integer childId = queue.removeFirst();
                if (visited.add(childId)) {
                    HttpAsserts.isFalse(parentIds.contains(childId), BAD_REQUEST, "{admin.user.tree.cycle}");
                    queue.addAll(children.getOrDefault(childId, List.of()));
                }
            }
        }

        List<SysUserDiagram> parents = Collections.copyToList(parentIds, parentId -> {
            SysUserDiagram relation = new SysUserDiagram();
            relation.setTenantId(tenantId);
            relation.setUserId(member.getUserId());
            relation.setParentId(parentId);
            return relation;
        });
        List<Integer> preParentIds = parentIds.isEmpty()
                ? userRepository.queryMemberParentIds(tenantId, member.getUserId()) : List.copyOf(preParents);
        Set<Integer> relatedUserIds = new HashSet<>(preParentIds);
        relatedUserIds.addAll(parentIds);
        Map<String, String> parentNames = new HashMap<>();
        userRepository.queryMemberNameOptions(tenantId, List.copyOf(relatedUserIds)).forEach(
                user -> parentNames.put(String.valueOf(user.getUserId()), user.getUserName()));
        Map<String, Object> before = new LinkedHashMap<>();
        before.put("userName", account.getUserName());
        before.put("userRank", preMember.getUserRank());
        before.put("remark", preMember.getRemark());
        before.put("parentIds", preParentIds);
        Map<String, Object> after = new LinkedHashMap<>();
        after.put("userRank", member.getUserRank());
        after.put("remark", member.getRemark());
        after.put("parentIds", parentIds);
        OperationContext.prepareContent(new OperationChangeBo(before, after, Map.of("parentId", parentNames)));
        tenantRepository.updateMember(member);
        userRepository.deleteMemberParents(tenantId, member.getUserId());
        userRepository.saveMemberParents(parents);
    }

    @CacheEvict(value = {USER_DIAGRAM, DEPT_USER_DIAGRAM}, key = "#tenantId")
    @Override
    public void updateMemberPost(Integer tenantId, UserPostUpdate postUpdate) {
        // 同一用户允许在多个部门及岗位任职，重复部门岗位不重复写入。
        Map<String, UserDeptAssign> assignments = new LinkedHashMap<>();
        Set<Integer> deptIds = new LinkedHashSet<>();
        for (UserDeptAssign assignment : postUpdate.getDeptPosts()) {
            HttpAsserts.isTrue(assignment.getPostId() == -1 || assignment.getPostId() > 0,
                    BAD_REQUEST, "{admin.dept.post.invalid}");
            assignments.put(assignment.getDeptId() + ":" + assignment.getPostId(), assignment);
            deptIds.add(assignment.getDeptId());
        }
        HttpAsserts.isTrue(postUpdate.getPrimaryDeptId() == null || deptIds.contains(postUpdate.getPrimaryDeptId()),
                BAD_REQUEST, "{admin.user.primary.invalid}");
        SysTenantUser member = tenantRepository.queryMember(tenantId, postUpdate.getUserId());
        if (member == null || member.getLeaveTime() != null) {
            return;
        }
        SysUser account = userRepository.queryAccountById(postUpdate.getUserId());
        HttpAsserts.isFalse("sysAdmin".equals(account.getUserAccount()), BAD_REQUEST, "{admin.user.protected}");
        HttpAsserts.equals(deptIds.size(), deptRepository.queryByIds(tenantId, List.copyOf(deptIds)).size(),
                BAD_REQUEST, "{admin.dept.parent.invalid}");
        Map<Integer, Set<Integer>> posts = new HashMap<>();
        if (assignments.values().stream().anyMatch(assignment -> assignment.getPostId() > 0)) {
            for (SysDeptPost relation : deptRepository.queryPostRelations(tenantId)) {
                posts.computeIfAbsent(relation.getDeptId(), id -> new HashSet<>()).add(relation.getPostId());
            }
        }
        for (UserDeptAssign assignment : assignments.values()) {
            HttpAsserts.isTrue(assignment.getPostId() == -1 || posts.getOrDefault(assignment.getDeptId(), Set.of()).contains(assignment.getPostId()),
                    BAD_REQUEST, "{admin.dept.post.invalid}");
        }
        // 部门负责人由部门管理维护，调整任职时保留仍然存在的负责关系。
        Set<Integer> leaderDeptIds = new HashSet<>();
        List<SysUserDept> prePosts = userRepository.queryMemberPosts(tenantId, postUpdate.getUserId());
        for (SysUserDept relation : prePosts) {
            if (relation.getIsLeader() == 1) {
                leaderDeptIds.add(relation.getDeptId());
            }
        }
        List<SysUserDept> memberships = Collections.copyToList(assignments.values(), assignment -> {
            SysUserDept relation = new SysUserDept();
            relation.setTenantId(tenantId);
            relation.setUserId(postUpdate.getUserId());
            relation.setDeptId(assignment.getDeptId());
            relation.setPostId(assignment.getPostId());
            relation.setIsPrimary(Objects.equals(postUpdate.getPrimaryDeptId(), assignment.getDeptId()) ? 1 : 0);
            relation.setIsLeader(leaderDeptIds.contains(assignment.getDeptId()) ? 1 : 0);
            return relation;
        });
        // 任职快照仅保留本次可修改的字段；负责人等其他属性不混入差异比较。
        List<Map<String, Object>> preAssignments = Collections.copyToList(prePosts,
                relation -> Map.of("deptId", relation.getDeptId(), "postId", relation.getPostId()));
        List<Map<String, Object>> newAssignments = Collections.copyToList(assignments.values(),
                assignment -> Map.of("deptId", assignment.getDeptId(), "postId", assignment.getPostId()));
        Map<String, Object> before = new LinkedHashMap<>();
        before.put("userName", account.getUserName());
        before.put("deptPosts", preAssignments);
        before.put("primaryDeptId", prePosts.stream().filter(relation -> relation.getIsPrimary() == 1)
                .map(SysUserDept::getDeptId).findFirst().orElse(null));
        Map<String, Object> after = new LinkedHashMap<>();
        after.put("deptPosts", newAssignments);
        after.put("primaryDeptId", postUpdate.getPrimaryDeptId());
        Set<String> deptPosts = new HashSet<>();
        prePosts.forEach(relation -> deptPosts.add(relation.getDeptId() + "-" + relation.getPostId()));
        assignments.values().forEach(assignment -> deptPosts.add(assignment.getDeptId() + "-" + assignment.getPostId()));
        Map<String, String> assignmentNames = new HashMap<>();
        for (DeptPostNameDto name : deptRepository.queryDeptPostNames(tenantId, List.copyOf(deptPosts))) {
            assignmentNames.put(name.getDeptPost(), name.getName());
        }
        Map<String, String> deptNames = new HashMap<>();
        Set<Integer> relatedDeptIds = new HashSet<>(deptIds);
        prePosts.forEach(relation -> relatedDeptIds.add(relation.getDeptId()));
        deptRepository.queryDeptOptions(tenantId, List.copyOf(relatedDeptIds)).forEach(
                dept -> deptNames.put(String.valueOf(dept.getDeptId()), dept.getDeptName()));
        OperationContext.prepareContent(new OperationChangeBo(before, after,
                Map.of("deptPost", assignmentNames, "deptId", deptNames)));
        userRepository.deleteMemberPosts(tenantId, List.of(postUpdate.getUserId()));
        userRepository.saveMemberPosts(memberships);
    }

    @Override
    public void updateMemberRole(Integer tenantId, UserRoleUpdate roleUpdate, String operator, Date operationTime) {
        SysTenantUser member = tenantRepository.queryMember(tenantId, roleUpdate.getUserId());
        if (member == null || member.getLeaveTime() != null) {
            return;
        }
        SysUser account = userRepository.queryAccountById(roleUpdate.getUserId());
        HttpAsserts.isFalse("sysAdmin".equals(account.getUserAccount()), BAD_REQUEST, "{admin.user.protected}");
        Set<Integer> preIds = new HashSet<>(userRepository.queryMemberRoleIds(tenantId, account.getUserId()));
        Set<Integer> roleIds = roleUpdate.getRoleIds();
        // 已有停用角色可以原样保留；新增授权只能选择当前租户启用的角色。
        List<SysRole> roles = roleRepository.queryByIds(tenantId, List.copyOf(roleIds));
        HttpAsserts.equals(roleIds.size(), roles.size(), BAD_REQUEST, "{admin.user.roles.invalid}");
        for (SysRole role : roles) {
            HttpAsserts.isTrue(preIds.contains(role.getRoleId()) || role.getRoleStatus() == EnableStatus.ENABLE,
                    BAD_REQUEST, "{admin.user.roles.invalid}");
        }
        Set<Integer> relatedRoleIds = new HashSet<>(preIds);
        relatedRoleIds.removeAll(roleIds);
        Map<String, String> roleNames = new HashMap<>();
        roles.forEach(role -> roleNames.put(String.valueOf(role.getRoleId()), role.getRoleName()));
        for (SysRole role : roleRepository.queryByIds(tenantId, List.copyOf(relatedRoleIds))) {
            roleNames.put(String.valueOf(role.getRoleId()), role.getRoleName());
        }
        OperationContext.prepareContent(new OperationChangeBo(
                Map.of("userName", account.getUserName(), "roleIds", List.copyOf(preIds)),
                Map.of("roleIds", roleIds), Map.of("roleId", roleNames)));
        // 只增删本次变化的授权，保留未变化记录的来源和授权时间。
        for (Integer id : preIds) {
            if (!roleIds.contains(id)) {
                userRepository.removeMemberRoles(tenantId, id, List.of(account.getUserId()));
            }
        }
        for (Integer id : roleIds) {
            if (!preIds.contains(id)) {
                SysUserRole grant = new SysUserRole();
                grant.setTenantId(tenantId);
                grant.setUserId(account.getUserId());
                grant.setRoleId(id);
                grant.setGrantType(RoleGrant.DIRECT);
                grant.setGrantedBy(operator);
                grant.setGrantedTime(operationTime);
                userRepository.grantMemberRole(grant);
            }
        }
    }

    @Override
    public void createAccount(SysUser account) {
        HttpAsserts.isFalse(userRepository.accountConflict(account.getUserAccount()),
                BAD_REQUEST, "{admin.user.account.conflict}", account.getUserAccount());
        userRepository.save(account);
    }

    @CacheEvict(value = {USER_DIAGRAM, DEPT_USER_DIAGRAM}, allEntries = true)
    @Override
    public void updateAccount(SysUser account) {
        HttpAsserts.isFalse("sysAdmin".equals(account.getUserAccount()), BAD_REQUEST, "{admin.user.protected}");
        userRepository.updateAccount(account);
    }

    @Override
    public void updateAccountStatus(SysUser account) {
        HttpAsserts.isFalse("sysAdmin".equals(account.getUserAccount()), BAD_REQUEST, "{admin.user.protected}");
        HttpAsserts.isFalse(account.getUserStatus() == EnableStatus.DISABLE
                && Objects.equals(account.getUpdateBy(), account.getUserAccount()), BAD_REQUEST, "{admin.user.self.disable}");
        userRepository.updateAccountStatus(account);
    }

    @CacheEvict(value = {USER_DIAGRAM, DEPT_USER_DIAGRAM}, allEntries = true)
    @Override
    public void deleteAccount(List<SysUser> users, String operator, Date operationTime) {
        for (SysUser account : users) {
            HttpAsserts.isFalse("sysAdmin".equals(account.getUserAccount()), BAD_REQUEST, "{admin.user.protected}");
            HttpAsserts.notEquals(operator, account.getUserAccount(), BAD_REQUEST, "{admin.user.forbid.self.delete}");
        }
        if (!users.isEmpty()) {
            userRepository.deleteAccounts(Collections.copyToList(users, SysUser::getUserId), operator, operationTime);
        }
    }

    @Override
    public void grantMemberRole(SysUserRole userRole) {
        userRepository.grantMemberRole(userRole);
    }

    @Override
    public void updateAccountProfile(SysUser account) {
        userRepository.updateAccountProfile(account);
    }

    @Override
    public void updateAccountMfa(SysUser account) {
        userRepository.updateAccountMfa(account);
    }

    @Override
    public void updateAccountAvatar(SysUser account) {
        userRepository.updateAccountAvatar(account);
    }

}
