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
import com.cowave.hub.admin.domain.sys.entity.SysDictType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class DictTypeCreate {

    /**
     * 所属模块
     */
    @NotBlank(message = "{admin.dict.type.module.null}")
    @Size(max = 100)
    private String moduleCode;

    /**
     * 类型编码
     */
    @NotBlank(message = "{admin.dict.type.code.null}")
    @Size(max = 100)
    private String typeCode;

    /**
     * 类型名称
     */
    @NotBlank(message = "{admin.dict.type.name.null}")
    @Size(max = 100)
    private String typeName;

    /**
     * 状态
     */
    @NotNull(message = "{admin.dict.type.status.null}")
    private EnableStatus status = EnableStatus.ENABLE;

    /**
     * 是否模板
     */
    @NotNull(message = "{admin.dict.type.template.null}")
    @Min(0)
    @Max(1)
    private Integer isTemplate = 0;

    /**
     * 备注
     */
    @Size(max = 200)
    private String remark;

    public SysDictType newType() {
        SysDictType type = new SysDictType();
        type.setModuleCode(moduleCode.trim());
        type.setTypeCode(typeCode.trim());
        type.setTypeName(typeName.trim());
        type.setStatus(status);
        type.setIsTemplate(isTemplate);
        type.setRemark(remark);
        return type;
    }
}
