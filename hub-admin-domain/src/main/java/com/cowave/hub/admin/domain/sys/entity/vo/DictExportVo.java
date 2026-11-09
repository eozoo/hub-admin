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
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.sys.entity.dto.DictDto;
import com.cowave.zoo.tools.Converts;
import com.cowave.zoo.framework.support.excel.EnumValConverter;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
@ExcelIgnoreUnannotated
@ColumnWidth(20)
public class DictExportVo {

    /**
     * 字典编码
     */
    @ExcelProperty("字典编码")
    private String dictCode;

    /**
     * 字典名称
     */
    @ExcelProperty("字典名称")
    private String dictName;

    /**
     * 字典值
     */
    @ExcelProperty("字典值")
    private String dictValue;

    /**
     * 值类型
     */
    @ExcelProperty("值类型")
    private String valueType;

    /**
     * 值转换器
     */
    @ExcelProperty("值转换器")
    private String valueParser;

    /**
     * 字典排序
     */
    @ExcelProperty("字典排序")
    private Integer dictOrder;

    /**
     * 是否默认项
     */
    @ExcelProperty("默认项")
    private String isDefault;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态", converter = EnumValConverter.class)
    private EnableStatus status;

    /**
     * 类型名称
     */
    @ExcelProperty("类型名称")
    private String typeName;

    /**
     * 模块名称
     */
    @ExcelProperty("所属模块")
    private String moduleName;

    /**
     * 备注
     */
    @ExcelProperty("备注")
    private String remark;

    public static DictExportVo fromDict(DictDto dict) {
        DictExportVo vo = Converts.copyProperties(dict, DictExportVo.class);
        vo.setIsDefault(dict.getIsDefault() == 1 ? "是" : "否");
        return vo;
    }
}
