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

import com.cowave.hub.admin.domain.rbac.entity.SysUserDiagram;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserNameDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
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
public class UserDiagramVo {

    /**
     * 路径节点标识
     */
    private String key;

    /**
     * 全局用户id，根节点为0
     */
    private Integer id;

    /**
     * 节点名称
     */
    private String name;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 主要岗位名称
     */
    private String postName;

    /**
     * 下级节点
     */
    private List<UserDiagramVo> children = new ArrayList<>();

    public static UserDiagramVo fromUsers(List<UserNameDto> users, List<SysUserDiagram> relations, String tenantName) {
        Map<Integer, UserNameDto> names = new LinkedHashMap<>();
        for (UserNameDto user : users) {
            names.put(user.getUserId(), user);
        }
        Map<Integer, Set<Integer>> children = new LinkedHashMap<>();
        Set<Integer> attached = new HashSet<>();
        for (SysUserDiagram relation : relations) {
            if (names.containsKey(relation.getUserId()) && names.containsKey(relation.getParentId())) {
                children.computeIfAbsent(relation.getParentId(), id -> new LinkedHashSet<>()).add(relation.getUserId());
                attached.add(relation.getUserId());
            }
        }
        UserDiagramVo root = new UserDiagramVo();
        root.setId(0);
        root.setKey("tenant");
        root.setName(tenantName);
        Set<Integer> visited = new HashSet<>();
        for (Integer id : names.keySet()) {
            if (!attached.contains(id)) {
                root.getChildren().add(node(id, "", names, children, new HashSet<>(), visited));
            }
        }
        // 缺失上级或历史闭环不能让人员从组织图中消失；同一人员允许在不同汇报分支下展示。
        for (Integer id : names.keySet()) {
            if (!visited.contains(id)) {
                root.getChildren().add(node(id, "", names, children, new HashSet<>(), visited));
            }
        }
        return root;
    }

    private static UserDiagramVo node(Integer id, String path, Map<Integer, UserNameDto> names,
                                      Map<Integer, Set<Integer>> children, Set<Integer> ancestors, Set<Integer> visited) {
        UserDiagramVo node = new UserDiagramVo();
        node.setKey(path + "/" + id);
        node.setId(id);
        node.setName(names.get(id).getUserName());
        node.setUserAvatar(names.get(id).getUserAvatar());
        node.setPostName(names.get(id).getPostName());
        visited.add(id);
        Set<Integer> branch = new HashSet<>(ancestors);
        branch.add(id);
        for (Integer child : children.getOrDefault(id, Set.of())) {
            if (!branch.contains(child)) {
                node.getChildren().add(node(child, node.getKey(), names, children, branch, visited));
            }
        }
        return node;
    }
}
