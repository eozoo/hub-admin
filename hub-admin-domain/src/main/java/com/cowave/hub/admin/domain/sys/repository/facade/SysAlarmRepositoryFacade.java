package com.cowave.hub.admin.domain.sys.repository.facade;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmHandle;
import com.cowave.hub.admin.domain.sys.entity.SysAlarm;
import com.cowave.hub.admin.domain.sys.entity.pto.AlarmPto;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmQuery;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysAlarmRepositoryFacade {

    /**
     * 列表
     */
    Page<AlarmPto> queryList(Integer tenantId, AlarmQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    AlarmPto queryById(Integer tenantId, Long id);

    /**
     * 处理记录
     */
    List<SysAlarmHandle> queryHandles(Integer tenantId, Long id);

    /**
     * 导出
     */
    List<AlarmPto> queryExport(Integer tenantId, AlarmQuery query);

    /**
     * 是否存在关联告警
     */
    boolean hasAlarms(Integer tenantId, Long id);

    /**
     * 同组查询
     */
    SysAlarm queryByGroup(Integer tenantId, Long typeId, String alarmCode);
}
