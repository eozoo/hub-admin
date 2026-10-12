package com.cowave.hub.admin.domain.sys.entity.command;

import jakarta.validation.constraints.*;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmHandle;
import com.cowave.hub.admin.domain.sys.enums.AlarmStatus;
import lombok.Getter;
import lombok.Setter;


/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AlarmHandle {

    /**
     * 告警主键
     */
    @NotNull(message = "{admin.alarm.id.null}")
    @Positive
    private Long id;

    /**
     * 目标状态
     */
    @NotNull(message = "{admin.alarm.status.null}")
    private AlarmStatus alarmStatus;

    /**
     * 处理说明
     */
    @Size(max = 500)
    private String handleMsg;

    public SysAlarmHandle newHandle() {
        SysAlarmHandle handle = new SysAlarmHandle();
        handle.setAlarmId(id);
        handle.setAfterStatus(alarmStatus);
        handle.setRemark(handleMsg);
        return handle;
    }
}
