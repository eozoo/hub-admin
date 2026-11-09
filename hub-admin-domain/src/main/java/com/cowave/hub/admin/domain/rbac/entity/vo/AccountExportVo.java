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

import com.cowave.hub.admin.domain.rbac.enums.AccountType;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import lombok.Getter;
import lombok.Setter;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.zoo.framework.support.excel.EnumValConverter;
import com.cowave.zoo.tools.Converts;

/**
 * @author shanhuiming
 */
@Getter
@Setter
@ExcelIgnoreUnannotated
@ColumnWidth(24)
public class AccountExportVo {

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
     * 用户花名
     */
    @ExcelProperty("用户花名")
    private String userNick;

    /**
     * 用户电话
     */
    @ExcelProperty("用户电话")
    private String userPhone;

    /**
     * 用户邮箱
     */
    @ExcelProperty("用户邮箱")
    private String userEmail;

    /**
     * 个性签名
     */
    @ExcelProperty("个性签名")
    private String userSign;

    /**
     * 账号类型
     */
    @ExcelProperty(value = "账号类型", converter = EnumValConverter.class)
    private AccountType userType;

    /**
     * 账号状态
     */
    @ExcelProperty(value = "账号状态", converter = EnumValConverter.class)
    private EnableStatus userStatus;

    /**
     * 账号备注
     */
    @ExcelProperty("账号备注")
    private String remark;

    public static AccountExportVo fromUser(SysUser user) {
        return Converts.copyProperties(user, AccountExportVo.class);
    }
}
