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

import com.cowave.hub.admin.domain.sys.entity.SysAlarmType;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.sys.enums.AlarmLevel;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import static com.cowave.hub.admin.domain.rbac.enums.EnableStatus.ENABLE;
import static com.cowave.hub.admin.domain.sys.enums.AlarmLevel.INFO;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AlarmTypeCreate {

    /**
     * 类型编码
     */
    @NotBlank(message = "{admin.alarm.type.code.null}")
    @Size(max = 128)
    private String typeCode;

    /**
     * 类型名称
     */
    @NotBlank(message = "{admin.alarm.type.name.null}")
    @Size(max = 128)
    private String typeName;

    /**
     * 详情模板
     */
    @Positive
    private Long templateId;

    /**
     * 默认级别
     */
    @NotNull(message = "{admin.alarm.level.null}")
    private AlarmLevel defaultLevel = INFO;

    /**
     * 启用状态
     */
    @NotNull(message = "{admin.alarm.type.status.null}")
    private EnableStatus status = ENABLE;

    /**
     * 描述
     */
    private String description;

    public SysAlarmType newAlarmType() {
        SysAlarmType type = new SysAlarmType();
        type.setTypeCode(typeCode);
        type.setTypeName(typeName);
        type.setTemplateId(templateId);
        type.setDefaultLevel(defaultLevel);
        type.setStatus(status);
        type.setDescription(description);
        return type;
    }
}
