package com.cowave.hub.admin.domain.sys.entity.pto;

import com.cowave.hub.admin.domain.sys.entity.SysAlarmType;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AlarmTypePto extends SysAlarmType {

    /**
     * 模板名称
     */
    private String templateName;
}
