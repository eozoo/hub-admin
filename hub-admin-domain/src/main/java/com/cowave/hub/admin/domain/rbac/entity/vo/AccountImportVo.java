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
import com.cowave.hub.admin.domain.rbac.entity.command.AccountCreate;
import com.cowave.zoo.tools.Converts;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
@ExcelIgnoreUnannotated
public class AccountImportVo {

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
     * 用户性别
     */
    @ExcelProperty("用户性别")
    private Integer userSex;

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
     * 备注
     */
    @ExcelProperty("备注")
    private String remark;

    public AccountCreate newUser(String password) {
        AccountCreate create = Converts.copyProperties(this, AccountCreate.class);
        create.setUserPasswd(password);
        return create;
    }
}
