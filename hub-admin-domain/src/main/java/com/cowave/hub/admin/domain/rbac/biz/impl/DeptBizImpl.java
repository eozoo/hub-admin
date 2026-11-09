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

import com.cowave.hub.admin.domain.rbac.biz.DeptBiz;
import com.cowave.hub.admin.domain.rbac.entity.SysDept;
import com.cowave.hub.admin.domain.rbac.entity.SysUserDept;
import com.cowave.hub.admin.domain.rbac.entity.SysDeptDiagram;
import com.cowave.hub.admin.domain.rbac.entity.SysDeptPost;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptMemberAssign;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptMemberUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptPostAssign;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptDto;
import com.cowave.hub.admin.domain.rbac.repository.DeptRepository;
import com.cowave.hub.admin.domain.rbac.repository.PostRepository;
import com.cowave.hub.admin.domain.rbac.repository.UserRepository;
import com.cowave.zoo.framework.access.operation.OperationContext;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Objects;

import static com.cowave.hub.admin.domain.AdminRedisKeys.*;
import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class DeptBizImpl implements DeptBiz {
    private final DeptRepository deptRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    @CacheEvict(value = {DEPT_DIAGRAM, DEPT_POST_DIAGRAM, DEPT_USER_DIAGRAM}, key = "#dept.tenantId")
    @Override
    public void create(SysDept dept, Set<Integer> parentIds) {
        validParents(dept, parentIds);
        HttpAsserts.isFalse(deptRepository.codeConflict(dept.getTenantId(), dept.getDeptCode(), null),
                BAD_REQUEST, "{admin.dept.code.conflict}");
        deptRepository.save(dept);
        deptRepository.saveParents(parentRelations(dept, parentIds));
    }

    @CacheEvict(value = {DEPT_DIAGRAM, DEPT_POST_DIAGRAM, DEPT_USER_DIAGRAM}, key = "#tenantId")
    @Override
    public void delete(Integer tenantId, List<Integer> deptIds) {
        List<SysDept> departments = deptRepository.queryByIds(tenantId, deptIds);
        List<Integer> ids = Collections.copyToList(departments, SysDept::getDeptId);
        if (ids.isEmpty()) {
            return;
        }
        // 可以同时删除选中的父子部门，但不能留下仍引用被删上级的子部门。
        for (SysDeptDiagram relation : deptRepository.queryDeptParents(tenantId)) {
            HttpAsserts.isFalse(ids.contains(relation.getParentId()) && !ids.contains(relation.getDeptId()),
                    BAD_REQUEST, "{admin.dept.child.forbid.delete}");
        }
        OperationContext.prepareContent(departments);
        userRepository.removeDeptMembers(tenantId, ids, List.of());
        deptRepository.removePosts(tenantId, ids, List.of());
        deptRepository.deleteRelations(tenantId, ids);
        deptRepository.delete(tenantId, ids);
    }

    @CacheEvict(value = {DEPT_DIAGRAM, DEPT_POST_DIAGRAM, DEPT_USER_DIAGRAM}, key = "#dept.tenantId")
    @Override
    public void update(SysDept dept, Set<Integer> parentIds) {
        DeptDto preDept = deptRepository.queryById(dept.getTenantId(), dept.getDeptId());
        if (preDept == null) {
            return;
        }
        boolean parentsChanged = !new HashSet<>(preDept.getParentIds()).equals(parentIds);
        if (parentsChanged) {
            validParents(dept, parentIds);
        }
        if (!Objects.equals(preDept.getDeptCode(), dept.getDeptCode())) {
            HttpAsserts.isFalse(deptRepository.codeConflict(dept.getTenantId(), dept.getDeptCode(), dept.getDeptId()),
                    BAD_REQUEST, "{admin.dept.code.conflict}");
        }
        OperationContext.prepareContent(preDept);
        deptRepository.updateDept(dept);
        // 仅替换行政隶属关系，保留其他类型的部门关系。
        if (parentsChanged) {
            deptRepository.deleteParents(dept.getTenantId(), List.of(dept.getDeptId()));
            deptRepository.saveParents(parentRelations(dept, parentIds));
        }
    }

    @CacheEvict(value = DEPT_POST_DIAGRAM, key = "#tenantId")
    @Override
    public void addPosts(Integer tenantId, DeptPostAssign postAssign) {
        List<Integer> ids = List.copyOf(postAssign.getPostIds());
        HttpAsserts.isTrue(postAssign.getDefaultPostId() == null || ids.contains(postAssign.getDefaultPostId()),
                BAD_REQUEST, "{admin.dept.post.invalid}");
        HttpAsserts.isTrue(deptRepository.exists(tenantId, postAssign.getDeptId()), BAD_REQUEST, "{admin.dept.not.exist}", postAssign.getDeptId());
        HttpAsserts.equals(ids.size(), postRepository.queryByIds(tenantId, ids).size(), BAD_REQUEST, "{admin.dept.post.invalid}");
        deptRepository.savePosts(tenantId, postAssign.getDeptId(), ids);
        if (postAssign.getDefaultPostId() != null) {
            // 先撤销原默认岗位，再指定新默认岗位，由唯一约束保证每个部门至多一项。
            deptRepository.clearDefaultPost(tenantId, postAssign.getDeptId());
            deptRepository.updateDefaultPost(tenantId, postAssign.getDeptId(), postAssign.getDefaultPostId());
        }
    }

    @CacheEvict(value = {DEPT_POST_DIAGRAM, DEPT_USER_DIAGRAM}, key = "#tenantId")
    @Override
    public void removePosts(Integer tenantId, Integer deptId, List<Integer> postIds) {
        if (postIds.isEmpty() || !deptRepository.exists(tenantId, deptId)) {
            return;
        }
        List<Integer> ids = Collections.filterCopyToList(deptRepository.queryPostRelations(tenantId, deptId),
                SysDeptPost::getPostId, post -> postIds.contains(post.getPostId()));
        if (ids.isEmpty()) {
            return;
        }
        // 取消岗位不等于退出部门，没有其他任职的成员保留一条无岗位关系。
        userRepository.preserveDeptMembers(tenantId, deptId, ids);
        userRepository.removeDeptPosts(tenantId, deptId, ids);
        deptRepository.removePosts(tenantId, List.of(deptId), ids);
    }

    @CacheEvict(value = DEPT_USER_DIAGRAM, key = "#tenantId")
    @Override
    public void addMembers(Integer tenantId, DeptMemberAssign memberAssign) {
        Integer deptId = memberAssign.getDeptId();
        List<DeptMemberAssign.Member> members = memberAssign.getMembers();
        List<Integer> userIds = Collections.copyToList(members, DeptMemberAssign.Member::getUserId);
        HttpAsserts.equals(userIds.size(), new HashSet<>(userIds).size(), BAD_REQUEST, "{admin.dept.members.invalid}");

        HttpAsserts.isTrue(deptRepository.exists(tenantId, deptId), BAD_REQUEST, "{admin.dept.not.exist}", deptId);
        HttpAsserts.equals((long) userIds.size(), userRepository.countMemberCandidates(tenantId, userIds),
                BAD_REQUEST, "{admin.dept.members.invalid}");

        // 所有人的任职一起校验，任一岗位不属于当前部门时整批不写入。
        Set<Integer> postIds = new HashSet<>();
        for (DeptMemberAssign.Member member : members) {
            postIds.addAll(member.getPostIds());
        }
        if (!postIds.isEmpty()) {
            Set<Integer> configuredIds = new HashSet<>(Collections.copyToList(
                    deptRepository.queryPostRelations(tenantId, deptId), SysDeptPost::getPostId));
            HttpAsserts.isTrue(configuredIds.containsAll(postIds), BAD_REQUEST, "{admin.dept.post.invalid}");
        }
        List<SysUserDept> memberships = new ArrayList<>();
        for (DeptMemberAssign.Member member : members) {
            List<Integer> assignedPostIds = member.getPostIds().isEmpty() ? List.of(-1) : List.copyOf(member.getPostIds());
            for (Integer postId : assignedPostIds) {
                SysUserDept membership = new SysUserDept();
                membership.setTenantId(tenantId);
                membership.setDeptId(deptId);
                membership.setUserId(member.getUserId());
                membership.setPostId(postId);
                memberships.add(membership);
            }
        }
        // 新增部门任职不调整已有主部门；已加入的成员保持原任职设置。
        userRepository.addDeptMembers(tenantId, deptId, memberships);
    }

    @CacheEvict(value = {USER_DIAGRAM, DEPT_USER_DIAGRAM}, key = "#tenantId")
    @Override
    public void updateMember(Integer tenantId, DeptMemberUpdate memberUpdate) {
        userRepository.updateMemberDeptLeader(tenantId, memberUpdate.getDeptId(),
                memberUpdate.getUserId(), memberUpdate.getLeader());
    }

    @CacheEvict(value = DEPT_USER_DIAGRAM, key = "#tenantId")
    @Override
    public void removeMembers(Integer tenantId, Integer deptId, List<Integer> userIds) {
        if (!userIds.isEmpty() && deptRepository.exists(tenantId, deptId)) {
            userRepository.removeDeptMembers(tenantId, List.of(deptId), userIds);
        }
    }

    private void validParents(SysDept dept, Set<Integer> parentIds) {
        if (dept.getDeptId() != null) {
            HttpAsserts.isFalse(parentIds.contains(dept.getDeptId()), BAD_REQUEST, "{admin.dept.tree.cycle}");
        }
        HttpAsserts.isFalse(parentIds.size() > 1 && parentIds.contains(0), BAD_REQUEST, "{admin.dept.parent.root}");
        List<Integer> ids = new ArrayList<>(parentIds);
        ids.remove(Integer.valueOf(0));
        HttpAsserts.equals(ids.size(), deptRepository.queryByIds(dept.getTenantId(), ids).size(),
                BAD_REQUEST, "{admin.dept.parent.invalid}");
        if (dept.getDeptId() == null) {
            return;
        }
        // 多上级关系沿每条分支检查，不能把本部门或任意下级设为上级。
        Map<Integer, List<Integer>> children = new HashMap<>();
        for (SysDeptDiagram relation : deptRepository.queryDeptParents(dept.getTenantId())) {
            children.computeIfAbsent(relation.getParentId(), id -> new ArrayList<>()).add(relation.getDeptId());
        }
        Deque<Integer> queue = new ArrayDeque<>(children.getOrDefault(dept.getDeptId(), List.of()));
        Set<Integer> visited = new HashSet<>();
        while (!queue.isEmpty()) {
            Integer id = queue.removeFirst();
            if (!visited.add(id)) {
                continue;
            }
            HttpAsserts.isFalse(parentIds.contains(id), BAD_REQUEST, "{admin.dept.tree.cycle}");
            queue.addAll(children.getOrDefault(id, List.of()));
        }
    }

    private List<SysDeptDiagram> parentRelations(SysDept dept, Set<Integer> parentIds) {
        return Collections.copyToList(parentIds, parentId -> {
            SysDeptDiagram relation = new SysDeptDiagram();
            relation.setTenantId(dept.getTenantId());
            relation.setDeptId(dept.getDeptId());
            relation.setParentId(parentId);
            return relation;
        });
    }
}
