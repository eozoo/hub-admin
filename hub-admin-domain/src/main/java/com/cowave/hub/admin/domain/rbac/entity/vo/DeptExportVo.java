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

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptDto;
import com.cowave.zoo.tools.Converts;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
@ExcelIgnoreUnannotated
@ColumnWidth(24)
public class DeptExportVo {

    /**
     * 部门名称
     */
    @ExcelProperty("部门名称")
    private String deptName;

    /**
     * 部门编码
     */
    @ExcelProperty("部门编码")
    private String deptCode;


    /**
     * 部门电话
     */
    @ExcelProperty("部门电话")
    private String deptPhone;

    /**
     * 部门地址
     */
    @ExcelProperty("部门地址")
    private String deptAddr;

    /**
     * 部门负责人
     */
    @ExcelProperty("部门负责人")
    private String leaderNames;

    /**
     * 部门类型
     */
    @ExcelProperty("部门类型")
    private String deptType;


    /**
     * 备注
     */
    @ExcelProperty("备注")
    private String remark;

    public static DeptExportVo fromDept(DeptDto dept) {
        return Converts.copyProperties(dept, DeptExportVo.class);
    }
}
