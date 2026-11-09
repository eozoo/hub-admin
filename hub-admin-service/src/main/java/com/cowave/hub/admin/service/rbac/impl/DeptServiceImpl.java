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

import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNodeConfig;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.rbac.biz.DeptBiz;
import com.cowave.hub.admin.domain.rbac.entity.SysDept;
import com.cowave.hub.admin.domain.rbac.entity.SysDeptPost;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptCreate;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptMemberAssign;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptMemberUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptPostAssign;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptUpdate;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptNameDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptPostDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptUserDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.PostDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserNameDto;
import com.cowave.hub.admin.domain.rbac.entity.query.DeptPostQuery;
import com.cowave.hub.admin.domain.rbac.entity.query.DeptQuery;
import com.cowave.hub.admin.domain.rbac.entity.query.DeptUserQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.DeptExportVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.DeptTreeVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.UserDirectoryVo;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac.repository.facade.DeptRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.repository.facade.PostRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.repository.facade.TenantRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.repository.facade.UserRepositoryFacade;
import com.cowave.hub.admin.service.rbac.DeptService;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class DeptServiceImpl implements DeptService {
    private final DeptBiz deptBiz;
    private final DeptRepositoryFacade deptRepositoryFacade;
    private final UserRepositoryFacade userRepositoryFacade;
    private final PostRepositoryFacade postRepositoryFacade;
    private final TenantRepositoryFacade tenantRepositoryFacade;

    @Override
    public List<DeptDto> list(DeptQuery query) {
        return deptRepositoryFacade.queryList(Access.tenantId(), query);
    }

    @Override
    public DeptDto info(Integer deptId) {
        return deptRepositoryFacade.queryById(Access.tenantId(), deptId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void create(DeptCreate deptCreate) {
        SysDept dept = deptCreate.newDept();
        dept.setTenantId(Access.tenantId());
        deptBiz.create(dept, deptCreate.getParentIds());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Integer> deptIds) {
        deptBiz.delete(Access.tenantId(), deptIds);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(DeptUpdate deptUpdate) {
        SysDept dept = deptUpdate.newDept();
        dept.setTenantId(Access.tenantId());
        dept.setUpdateBy(Access.userAccount());
        dept.setUpdateTime(Access.accessTime());
        deptBiz.update(dept, deptUpdate.getParentIds());
    }

    @Override
    public List<DeptExportVo> export(DeptQuery query) {
        return Collections.copyToList(deptRepositoryFacade.queryList(Access.tenantId(), query), DeptExportVo::fromDept);
    }

    @Override
    public List<Tree<Integer>> queryDiagram(Integer deptId) {
        Integer tenantId = Access.tenantId();
        // 多上级部门按每条隶属路径展示，根节点代表当前租户。
        List<DeptDto> departments = deptRepositoryFacade.queryList(tenantId, new DeptQuery());
        List<DeptNameDto> names = Collections.copyToList(departments, DeptNameDto::fromDept);
        List<DeptTreeVo> roots = DeptTreeVo.fromDepartments(names, deptRepositoryFacade.queryDeptParents(tenantId));
        Tree<Integer> root = new Tree<>(new TreeNodeConfig().setNameKey("label").setParentIdKey("pid"));
        root.setId(0);
        root.setParentId(-1);
        root.setName(tenantRepositoryFacade.queryById(tenantId).getTenantName());
        root.setChildren(Collections.copyToList(roots, this::departmentTree));
        if (deptId == null || deptId == 0) {
            return List.of(root);
        }
        Deque<Tree<Integer>> queue = new ArrayDeque<>(root.getChildren());
        while (!queue.isEmpty()) {
            Tree<Integer> node = queue.removeFirst();
            if (deptId.equals(node.getId())) {
                return List.of(node);
            }
            if (node.getChildren() != null) {
                queue.addAll(node.getChildren());
            }
        }
        return List.of();
    }

    @Override
    public Tree<String> queryPostDiagram() {
        Integer tenantId = Access.tenantId();
        // 先构造部门骨架，再按部门追加岗位，保持流程选择使用的部门-岗位标识。
        Tree<String> root = stringDepartmentTree(queryDiagram(null).get(0));
        Map<Integer, List<SysDeptPost>> relations = new HashMap<>();
        Set<Integer> assigned = new HashSet<>();
        for (SysDeptPost relation : deptRepositoryFacade.queryPostRelations(tenantId)) {
            relations.computeIfAbsent(relation.getDeptId(), id -> new ArrayList<>()).add(relation);
            assigned.add(relation.getPostId());
        }
        Map<Integer, PostDto> posts = new LinkedHashMap<>();
        for (PostDto post : postRepositoryFacade.queryDiagram(tenantId)) {
            if (post.getPostStatus() == EnableStatus.ENABLE) {
                posts.put(post.getPostId(), post);
            }
        }
        // 各部门显示其直接关联岗位；没有配置到任何部门的岗位挂在租户根节点。
        Deque<Tree<String>> queue = new ArrayDeque<>(List.of(root));
        while (!queue.isEmpty()) {
            Tree<String> node = queue.removeFirst();
            List<Tree<String>> children = new ArrayList<>(node.getChildren() == null ? List.of() : node.getChildren());
            queue.addAll(children);
            Integer id = Integer.valueOf(node.getId().split("-")[0]);
            for (SysDeptPost relation : relations.getOrDefault(id, List.of())) {
                PostDto post = posts.get(relation.getPostId());
                if (post != null) {
                    Tree<String> leaf = new Tree<>();
                    leaf.setId(id + "-" + post.getPostId());
                    leaf.put("label", post.getPostName());
                    leaf.put("content", node.get("label") + "/" + post.getPostName());
                    children.add(leaf);
                }
            }
            if (id == 0) {
                for (PostDto post : posts.values()) {
                    if (!assigned.contains(post.getPostId())) {
                        Tree<String> leaf = new Tree<>();
                        leaf.setId("0-" + post.getPostId());
                        leaf.put("label", post.getPostName());
                        leaf.put("content", post.getPostName());
                        children.add(leaf);
                    }
                }
            }
            node.setChildren(children);
            node.put("isDisabled", true);
        }
        return root;
    }

    @Override
    public Tree<String> queryUserDiagram() {
        Integer tenantId = Access.tenantId();
        List<UserDirectoryVo> directory = UserDirectoryVo.fromUsers(deptRepositoryFacade.queryDeptOptions(tenantId),
                deptRepositoryFacade.queryDeptParents(tenantId), userRepositoryFacade.queryMemberNameOptions(tenantId),
                userRepositoryFacade.queryMemberDepts(tenantId), tenantId,
                tenantRepositoryFacade.queryById(tenantId).getTenantName());
        return directoryTree(directory.get(0));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addPosts(DeptPostAssign postAssign) {
        deptBiz.addPosts(Access.tenantId(), postAssign);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void removePosts(Integer deptId, List<Integer> postIds) {
        deptBiz.removePosts(Access.tenantId(), deptId, postIds);
    }

    @Override
    public Page<DeptPostDto> queryConfiguredPosts(DeptPostQuery query, long pageIndex, long pageSize) {
        return deptRepositoryFacade.queryPosts(Access.tenantId(), query, true, pageIndex, pageSize);
    }

    @Override
    public Page<DeptPostDto> queryUnConfiguredPosts(DeptPostQuery query, long pageIndex, long pageSize) {
        return deptRepositoryFacade.queryPosts(Access.tenantId(), query, false, pageIndex, pageSize);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addMembers(DeptMemberAssign memberAssign) {
        deptBiz.addMembers(Access.tenantId(), memberAssign);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateMember(DeptMemberUpdate memberUpdate) {
        deptBiz.updateMember(Access.tenantId(), memberUpdate);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void removeMembers(Integer deptId, List<Integer> userIds) {
        deptBiz.removeMembers(Access.tenantId(), deptId, userIds);
    }

    @Override
    public Page<DeptUserDto> queryJoinedMembers(DeptUserQuery query, long pageIndex, long pageSize) {
        return userRepositoryFacade.queryDeptMembers(Access.tenantId(), query, true, pageIndex, pageSize);
    }

    @Override
    public Page<DeptUserDto> queryUnJoinedMembers(DeptUserQuery query, long pageIndex, long pageSize) {
        return userRepositoryFacade.queryDeptMembers(Access.tenantId(), query, false, pageIndex, pageSize);
    }

    @Override
    public List<UserNameDto> queryCandidatesByCode(String deptCode) {
        return userRepositoryFacade.queryCandidatesByDeptCode(Access.tenantId(), deptCode);
    }

    @Override
    public List<String> queryNamesById(List<Integer> deptIds) {
        return Collections.copyToList(deptRepositoryFacade.queryDeptOptions(Access.tenantId(), deptIds), DeptNameDto::getDeptName);
    }

    @Override
    public List<DeptTreeVo> deptOptions() {
        Integer tenantId = Access.tenantId();
        return DeptTreeVo.fromDepartments(deptRepositoryFacade.queryDeptOptions(tenantId),
                deptRepositoryFacade.queryDeptParents(tenantId), tenantId,
                tenantRepositoryFacade.queryById(tenantId).getTenantName());
    }

    private Tree<Integer> departmentTree(DeptTreeVo department) {
        Tree<Integer> tree = new Tree<>(new TreeNodeConfig().setNameKey("label").setParentIdKey("pid"));
        tree.setId(department.getDeptId());
        tree.setName(department.getLabel());
        tree.setChildren(Collections.copyToList(department.getChildren(), this::departmentTree));
        return tree;
    }

    private Tree<String> stringDepartmentTree(Tree<Integer> department) {
        Tree<String> tree = new Tree<>();
        tree.setId(department.getId() + "-0");
        tree.put("label", department.getName());
        tree.setChildren(Collections.copyToList(department.getChildren(), this::stringDepartmentTree));
        return tree;
    }

    private Tree<String> directoryTree(UserDirectoryVo node) {
        Tree<String> tree = new Tree<>();
        tree.setId(node.getUserId() == null ? node.getKey() : String.valueOf(node.getUserId()));
        tree.put("label", node.getLabel());
        tree.put("isDisabled", node.isDisabled());
        tree.setChildren(Collections.copyToList(node.getChildren(), this::directoryTree));
        return tree;
    }
}
