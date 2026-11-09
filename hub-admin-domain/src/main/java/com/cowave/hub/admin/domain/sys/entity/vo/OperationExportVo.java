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
package com.cowave.hub.admin.domain.sys.entity.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.cowave.hub.admin.domain.sys.entity.SysOperation;
import com.cowave.hub.admin.domain.sys.enums.OperationStatus;
import com.cowave.zoo.framework.support.excel.DateConverter;
import com.cowave.zoo.framework.support.excel.EnumValConverter;
import com.cowave.zoo.tools.Converts;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;

/**
 * @author shanhuiming
 */
@Getter
@Setter
@ExcelIgnoreUnannotated
public class OperationExportVo {

    /**
     * 操作模块
     */
    @ExcelProperty(value = "操作模块")
    private String opModule;

    /**
     * 操作类型
     */
    @ExcelProperty(value = "操作类型")
    private String opType;

    /**
     * 操作动作
     */
    @ExcelProperty(value = "操作动作")
    private String opAction;

    /**
     * 操作时间
     */
    @ExcelProperty(value = "操作时间", converter = DateConverter.class)
    private Date opTime;

    /**
     * 操作结果
     */
    @ExcelProperty(value = "操作结果", converter = EnumValConverter.class)
    private OperationStatus opStatus;

    /**
     * 操作人
     */
    @ExcelProperty(value = "操作人")
    private String userName;

    /**
     * 操作账号
     */
    @ExcelProperty(value = "操作账号")
    private String userAccount;

    /**
     * 访问IP
     */
    @ExcelProperty(value = "访问IP")
    private String ip;

    /**
     * 请求地址
     */
    @ExcelProperty(value = "请求地址")
    private String url;

    /**
     * 操作描述
     */
    @ExcelProperty(value = "操作描述")
    private String opDesc;

    public static OperationExportVo fromOperation(SysOperation operation) {
        OperationExportVo vo = Converts.copyProperties(operation, OperationExportVo.class);
        if (operation.getAccess() != null) {
            vo.setUserName(operation.getAccess().getAccessUserName());
            vo.setUserAccount(operation.getAccess().getAccessUserAccount());
        }
        return vo;
    }
}
