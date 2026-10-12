package com.cowave.hub.admin.domain.rbac2.entity.pto;

import com.cowave.hub.admin.domain.rbac2.entity.SysDept;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class DeptNamePto {

    /**
     * 部门id
     */
    private Integer deptId;

    /**
     * 部门名称
     */
    private String deptName;

    public static DeptNamePto fromDept(SysDept dept) {
        DeptNamePto pto = new DeptNamePto();
        pto.setDeptId(dept.getDeptId());
        pto.setDeptName(dept.getDeptName());
        return pto;
    }
}
