package com.cowave.hub.admin.domain.sys.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.sys.entity.SysAlarm;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmHandle;
import com.cowave.hub.admin.domain.sys.enums.AlarmStatus;
import com.cowave.hub.admin.domain.sys.repository.facade.SysAlarmRepositoryFacade;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysAlarmRepository extends SysAlarmRepositoryFacade, IService<SysAlarm> {

    /**
     * 删除
     */
    void deleteAlarms(Integer tenantId, List<Long> ids);

    /**
     * 删除处理记录
     */
    void deleteHandles(Integer tenantId, List<Long> ids);

    /**
     * 处理
     */
    boolean updateAlarm(SysAlarm alarm, AlarmStatus beforeStatus);

    /**
     * 新增处理记录
     */
    void createHandle(SysAlarmHandle handle);

    /**
     * 新增
     */
    int createAlarm(SysAlarm alarm);

    /**
     * 累计次数
     */
    boolean accumulateAlarm(SysAlarm alarm, AlarmStatus beforeStatus);
}
