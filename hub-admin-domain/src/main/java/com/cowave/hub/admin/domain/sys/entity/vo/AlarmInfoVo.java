package com.cowave.hub.admin.domain.sys.entity.vo;

import com.cowave.hub.admin.domain.sys.entity.SysAlarmHandle;
import com.cowave.hub.admin.domain.sys.entity.DetailSchema;
import com.cowave.hub.admin.domain.sys.entity.pto.AlarmPto;
import com.cowave.zoo.tools.Converts;
import com.cowave.zoo.tools.Collections;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AlarmInfoVo extends AlarmPto {

    /**
     * 告警处理
     */
    private List<AlarmHandleVo> handles;

    /**
     * 解决人
     */
    private String resolveUserName;

    /**
     * 内容模板
     */
    private DetailSchema detailSchema;

    public static AlarmInfoVo fromAlarm(AlarmPto alarm, List<SysAlarmHandle> handles) {
        AlarmInfoVo vo = Converts.copyProperties(alarm, AlarmInfoVo.class);
        vo.setHandles(Collections.copyToList(handles, AlarmHandleVo::fromHandle));
        return vo;
    }
}
