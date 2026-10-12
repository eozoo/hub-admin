package com.cowave.hub.admin.service.sys;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmHandle;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmRecord;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmQuery;
import com.cowave.hub.admin.domain.sys.entity.pto.AlarmPto;
import com.cowave.hub.admin.domain.sys.entity.vo.AlarmInfoVo;
import com.cowave.hub.admin.domain.sys.entity.vo.AlarmExportVo;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysAlarmService {

    /**
     * 列表
     */
    Page<AlarmPto> list(AlarmQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    AlarmInfoVo info(Long id);

    /**
     * 删除
     */
    void delete(List<Long> ids);

    /**
     * 导出
     */
    List<AlarmExportVo> export(AlarmQuery query);

    /**
     * 处理
     */
    void handle(AlarmHandle alarmHandle);

    /**
     * 记录
     */
    void record(AlarmRecord alarmRecord);
}
