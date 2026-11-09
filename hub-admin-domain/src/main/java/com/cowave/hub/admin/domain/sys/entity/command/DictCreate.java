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
package com.cowave.hub.admin.domain.sys.entity.command;

import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.sys.entity.SysDict;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class DictCreate {

    /**
     * 类型编码
     */
    @NotBlank(message = "{admin.dict.type.code.null}")
    @Size(max = 100)
    private String typeCode;

    /**
     * 字典编码
     */
    @NotBlank(message = "{admin.dict.code.null}")
    @Size(max = 100)
    private String dictCode;

    /**
     * 字典名称
     */
    @NotBlank(message = "{admin.dict.name.null}")
    @Size(max = 100)
    private String dictName;

    /**
     * 字典值
     */
    private String dictValue;

    /**
     * 值类型
     */
    @Pattern(regexp = "string|int32|int64|bool|float|double|decimal|datetime|custom")
    private String valueType = "string";

    /**
     * 值转换器
     */
    @Size(max = 100)
    private String valueParser;

    /**
     * 排序
     */
    @NotNull(message = "{admin.dict.order.null}")
    @Min(0)
    private Integer dictOrder = 0;

    /**
     * 默认项
     */
    @NotNull(message = "{admin.dict.default.null}")
    @Min(0)
    @Max(1)
    private Integer isDefault = 0;

    /**
     * 展示样式
     */
    @Size(max = 100)
    private String css;

    /**
     * 状态
     */
    @NotNull(message = "{admin.dict.status.null}")
    private EnableStatus status = EnableStatus.ENABLE;

    /**
     * 是否模板
     */
    @NotNull(message = "{admin.dict.template.null}")
    @Min(0)
    @Max(1)
    private Integer isTemplate = 0;

    /**
     * 备注
     */
    @Size(max = 200)
    private String remark;

    public SysDict newDict() {
        SysDict dict = new SysDict();
        dict.setTypeCode(typeCode.trim());
        dict.setDictCode(dictCode.trim());
        dict.setDictName(dictName.trim());
        dict.setDictValue(dictValue);
        dict.setValueType(StringUtils.defaultIfBlank(valueType, "string"));
        dict.setValueParser(valueParser);
        dict.setDictOrder(dictOrder);
        dict.setIsDefault(isDefault);
        dict.setCss(css);
        dict.setStatus(status);
        dict.setIsTemplate(isTemplate);
        dict.setRemark(remark);
        return dict;
    }
}
