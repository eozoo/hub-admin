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
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadFontStyle;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.excel.enums.poi.HorizontalAlignmentEnum;
import com.cowave.hub.admin.domain.sys.entity.SysConfig;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
@ExcelIgnoreUnannotated
@HeadRowHeight(20)
@ColumnWidth(20)
@HeadFontStyle(fontHeightInPoints = 10)
@ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.LEFT)
public class ConfigExportVo {

    /**
     * 配置id
     */
    @ExcelProperty("配置id")
    private Integer configId;

    /**
     * 配置名称
     */
    @ExcelProperty("配置名称")
    private String configName;

    /**
     * 配置key
     */
    @ExcelProperty("配置key")
    @ColumnWidth(40)
    private String configKey;

    /**
     * 配置值
     */
    @ExcelProperty("配置值")
    private String configValue;

    /**
     * 值类型
     */
    @ExcelProperty("值类型")
    private String valueType;

    /**
     * 值转换器
     */
    @ExcelProperty("值转换器")
    @ColumnWidth(60)
    private String valueParser;

    /**
     * 系统内置
     */
    @ExcelProperty("系统内置")
    private String isDefault;

    /**
     * 备注
     */
    @ExcelProperty("备注")
    @ColumnWidth(80)
    private String remark;

    public static ConfigExportVo fromConfig(SysConfig config) {
        ConfigExportVo vo = new ConfigExportVo();
        vo.setConfigId(config.getConfigId());
        vo.setConfigName(config.getConfigName());
        vo.setConfigKey(config.getConfigKey());
        vo.setConfigValue(config.getConfigValue());
        vo.setValueType(config.getValueType());
        vo.setValueParser(config.getValueParser());
        vo.setIsDefault(config.getIsDefault() == 1 ? "是" : "否");
        vo.setRemark(config.getRemark());
        return vo;
    }
}
