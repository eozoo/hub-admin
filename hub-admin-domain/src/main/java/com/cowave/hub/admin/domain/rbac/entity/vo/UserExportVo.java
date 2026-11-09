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
import com.cowave.hub.admin.domain.rbac.entity.dto.UserDto;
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
@ColumnWidth(24)
public class UserExportVo {

    /**
     * 用户账号
     */
    @ExcelProperty("用户账号")
    private String userAccount;

    /**
     * 用户名称
     */
    @ExcelProperty("用户名称")
    private String userName;

    /**
     * 角色
     */
    @ExcelProperty("角色")
    private String roleNames;

    /**
     * 部门
     */
    @ExcelProperty("部门")
    private String deptName;

    /**
     * 岗位
     */
    @ExcelProperty("岗位")
    private String postName;

    /**
     * 成员编码
     */
    @ExcelProperty("成员编码")
    private String userCode;

    /**
     * 职级
     */
    @ExcelProperty("职级")
    private String userRank;

    /**
     * 成员状态
     */
    @ExcelProperty(value = "成员状态", converter = EnumValConverter.class)
    private EnableStatus memberStatus;

    public static UserExportVo fromUser(UserDto user) {
        return Converts.copyProperties(user, UserExportVo.class);
    }
}
