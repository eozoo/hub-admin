package com.cowave.hub.admin.domain.sys.biz;

import com.cowave.hub.admin.domain.sys.entity.SysAlarm;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmHandle;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysAlarmBiz {

    /**
     * 删除
     */
    void delete(Integer tenantId, List<Long> ids);

    /**
     * 处理
     */
    void handle(SysAlarmHandle handle);

    /**
     * 记录
     */
    void record(SysAlarm alarm, String typeCode, Date occurTime);
}
