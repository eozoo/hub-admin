package com.cowave.hub.admin.domain.sys.entity.command;

import com.cowave.hub.admin.domain.sys.entity.SysAlarmType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AlarmTypeUpdate extends AlarmTypeCreate {

    /**
     * 类型id
     */
    @NotNull(message = "{admin.alarm.type.id.null}")
    @Positive
    private Long id;

    @Override
    public SysAlarmType newAlarmType() {
        SysAlarmType type = super.newAlarmType();
        type.setId(id);
        return type;
    }
}
