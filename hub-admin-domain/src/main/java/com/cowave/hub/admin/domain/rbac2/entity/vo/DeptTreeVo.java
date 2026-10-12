package com.cowave.hub.admin.domain.rbac2.entity.vo;

import com.cowave.hub.admin.domain.rbac2.entity.SysDeptDiagram;
import com.cowave.hub.admin.domain.rbac2.entity.pto.DeptNamePto;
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
public class DeptTreeVo {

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
     * 是否不可选择
     */
    private boolean disabled;

    /**
     * 子节点
     */
    private List<DeptTreeVo> children = new ArrayList<>();

    public static List<DeptTreeVo> fromDepartments(List<DeptNamePto> departments, List<SysDeptDiagram> relations,
                                                 Integer tenantId, String tenantName) {
        DeptTreeVo root = new DeptTreeVo();
        root.setKey("tenant:" + tenantId);
        root.setLabel(tenantName);
        root.setDisabled(true);
        root.setChildren(fromDepartments(departments, relations));
        return List.of(root);
    }

    public static List<DeptTreeVo> fromDepartments(List<DeptNamePto> departments, List<SysDeptDiagram> relations) {
        Map<Integer, DeptNamePto> names = new LinkedHashMap<>();
        for (DeptNamePto department : departments) {
            names.put(department.getDeptId(), department);
        }
        Map<Integer, Set<Integer>> children = new LinkedHashMap<>();
        Set<Integer> attached = new LinkedHashSet<>();
        for (SysDeptDiagram relation : relations) {
            if (names.containsKey(relation.getParentId()) && names.containsKey(relation.getDeptId())
                    && !relation.getParentId().equals(relation.getDeptId())) {
                children.computeIfAbsent(relation.getParentId(), id -> new LinkedHashSet<>()).add(relation.getDeptId());
                attached.add(relation.getDeptId());
            }
        }
        List<DeptTreeVo> roots = new ArrayList<>();
        Set<Integer> visited = new LinkedHashSet<>();
        for (Integer id : names.keySet()) {
            if (!attached.contains(id)) {
                roots.add(departmentNode(id, "", names, children, new LinkedHashSet<>(), visited));
            }
        }
        // 缺失上级或闭环关系不能让部门在通讯录中消失。
        for (Integer id : names.keySet()) {
            if (!visited.contains(id)) {
                roots.add(departmentNode(id, "", names, children, new LinkedHashSet<>(), visited));
            }
        }
        return roots;
    }

    private static DeptTreeVo departmentNode(Integer id, String path, Map<Integer, DeptNamePto> names,
            Map<Integer, Set<Integer>> children, Set<Integer> ancestors, Set<Integer> visited) {
        DeptTreeVo node = new DeptTreeVo();
        node.setKey(path + "/dept:" + id);
        node.setLabel(names.get(id).getDeptName());
        node.setDeptId(id);
        visited.add(id);
        Set<Integer> branch = new LinkedHashSet<>(ancestors);
        branch.add(id);
        for (Integer child : children.getOrDefault(id, Set.of())) {
            if (!branch.contains(child)) {
                node.getChildren().add(departmentNode(child, node.getKey(), names, children, branch, visited));
            }
        }
        return node;
    }

}
