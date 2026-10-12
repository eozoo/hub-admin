package com.cowave.hub.admin.domain.sys.entity.command;

import com.cowave.hub.admin.domain.sys.entity.SysAlarmType;
import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import com.cowave.hub.admin.domain.sys.enums.AlarmLevel;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import static com.cowave.hub.admin.domain.rbac2.enums.EnableStatus.ENABLE;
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
