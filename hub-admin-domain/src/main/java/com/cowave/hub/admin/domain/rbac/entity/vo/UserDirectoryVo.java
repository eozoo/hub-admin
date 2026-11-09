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

import com.cowave.hub.admin.domain.rbac.entity.SysDeptDiagram;
import com.cowave.hub.admin.domain.rbac.entity.SysUserDept;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptNameDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserNameDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class UserDirectoryVo {

    /**
     * 节点标识
     */
    private String key;

    /**
     * 节点名称
     */
    private String label;

    /**
     * 部门id
     */
    private Integer deptId;

    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 用户账号
     */
    private String userAccount;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 是否禁止选择
     */
    private boolean disabled;

    /**
     * 子节点
     */
    private List<UserDirectoryVo> children = new ArrayList<>();

    public static List<UserDirectoryVo> fromUsers(List<DeptNameDto> departments, List<SysDeptDiagram> relations,
                                                  List<UserNameDto> users, List<SysUserDept> memberships, Integer tenantId, String tenantName) {
        List<UserDirectoryVo> roots = new ArrayList<>();
        for (DeptTreeVo department : DeptTreeVo.fromDepartments(departments, relations)) {
            roots.add(fromDepartment(department));
        }
        Map<Integer, UserNameDto> names = new LinkedHashMap<>();
        for (UserNameDto user : users) {
            names.put(user.getUserId(), user);
        }
        Map<Integer, Set<Integer>> members = new LinkedHashMap<>();
        Set<Integer> departmentIds = new LinkedHashSet<>();
        for (DeptNameDto department : departments) {
            departmentIds.add(department.getDeptId());
        }
        Set<Integer> grouped = new LinkedHashSet<>();
        for (SysUserDept membership : memberships) {
            if (departmentIds.contains(membership.getDeptId()) && names.containsKey(membership.getUserId())) {
                members.computeIfAbsent(membership.getDeptId(), id -> new LinkedHashSet<>()).add(membership.getUserId());
                grouped.add(membership.getUserId());
            }
        }
        for (UserDirectoryVo root : roots) {
            appendUsers(root, members, names);
        }
        UserDirectoryVo root = new UserDirectoryVo();
        root.setKey("tenant:" + tenantId);
        root.setLabel(tenantName);
        root.setDisabled(true);
        root.getChildren().addAll(roots);
        for (UserNameDto user : users) {
            if (!grouped.contains(user.getUserId())) {
                root.getChildren().add(userNode(user, root.getKey()));
            }
        }
        return List.of(root);
    }

    private static UserDirectoryVo fromDepartment(DeptTreeVo department) {
        UserDirectoryVo node = new UserDirectoryVo();
        node.setKey(department.getKey());
        node.setLabel(department.getLabel());
        node.setDeptId(department.getDeptId());
        node.setDisabled(true);
        for (DeptTreeVo child : department.getChildren()) {
            node.getChildren().add(fromDepartment(child));
        }
        return node;
    }

    private static void appendUsers(UserDirectoryVo node, Map<Integer, Set<Integer>> memberships,
            Map<Integer, UserNameDto> users) {
        for (UserDirectoryVo child : node.getChildren()) {
            appendUsers(child, memberships, users);
        }
        for (Integer id : memberships.getOrDefault(node.getDeptId(), Set.of())) {
            node.getChildren().add(userNode(users.get(id), node.getKey()));
        }
    }

    private static UserDirectoryVo userNode(UserNameDto user, String path) {
        UserDirectoryVo node = new UserDirectoryVo();
        node.setKey(path + "/user:" + user.getUserId());
        node.setLabel(user.getUserName());
        node.setUserId(user.getUserId());
        node.setUserAccount(user.getUserAccount());
        node.setUserAvatar(user.getUserAvatar());
        return node;
    }
}
