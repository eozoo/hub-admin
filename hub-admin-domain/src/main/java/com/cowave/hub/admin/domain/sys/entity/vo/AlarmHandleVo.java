package com.cowave.hub.admin.domain.sys.entity.vo;

import com.cowave.hub.admin.domain.sys.entity.SysAlarmHandle;
import com.cowave.zoo.tools.Converts;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AlarmHandleVo extends SysAlarmHandle {

    /**
     * 操作人名称
     */
    private String operatorName;

    public static AlarmHandleVo fromHandle(SysAlarmHandle handle) {
        return Converts.copyProperties(handle, AlarmHandleVo.class);
    }
}
