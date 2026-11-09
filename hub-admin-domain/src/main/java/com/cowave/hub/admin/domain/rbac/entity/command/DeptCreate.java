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
package com.cowave.hub.admin.domain.rbac.entity.command;

import com.cowave.hub.admin.domain.rbac.entity.SysDept;
import com.cowave.zoo.tools.Converts;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class DeptCreate {

    /**
     * 部门名称
     */
    @NotBlank(message = "{admin.dept.name.null}")
    @Size(max = 128)
    private String deptName;


    /**
     * 部门编码
     */
    @NotBlank(message = "{admin.dept.code.null}")
    @Size(max = 64)
    private String deptCode;

    /**
     * 部门类型
     */
    @Size(max = 64)
    private String deptType;


    /**
     * 部门电话
     */
    @Size(max = 64)
    private String deptPhone;

    /**
     * 部门地址
     */
    @Size(max = 512)
    private String deptAddr;

    /**
     * 上级部门id，0表示租户根节点
     */
    @NotEmpty(message = "{admin.dept.parentIds.null}")
    private Set<@NotNull(message = "{admin.dept.id.null}") @Min(0) Integer> parentIds;

    /**
     * 备注
     */
    @Size(max = 200)
    private String remark;

    public SysDept newDept() {
        SysDept dept = Converts.copyProperties(this, SysDept.class);
        dept.setDeptName(deptName.trim());
        dept.setDeptCode(deptCode.trim());
        return dept;
    }
}
