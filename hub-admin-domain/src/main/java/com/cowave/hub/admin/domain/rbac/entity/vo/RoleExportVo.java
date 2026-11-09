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
import com.cowave.hub.admin.domain.rbac.entity.SysRole;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.zoo.framework.support.excel.EnumValConverter;
import com.cowave.zoo.tools.Converts;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
@ExcelIgnoreUnannotated
public class RoleExportVo {

    /**
     * 角色名称
     */
    @ExcelProperty("角色名称")
    private String roleName;

    /**
     * 角色编码
     */
    @ExcelProperty("角色编码")
    private String roleCode;

    /**
     * 角色类型
     */
    @ExcelProperty("角色类型")
    private String roleType;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态", converter = EnumValConverter.class)
    private EnableStatus roleStatus;

    /**
     * 备注
     */
    @ExcelProperty("备注")
    private String remark;

    public static RoleExportVo fromRole(SysRole role) {
        return Converts.copyProperties(role, RoleExportVo.class);
    }

}
