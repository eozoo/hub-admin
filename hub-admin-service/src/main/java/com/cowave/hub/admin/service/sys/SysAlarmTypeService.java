package com.cowave.hub.admin.service.sys;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTypeCreate;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTypeUpdate;
import com.cowave.hub.admin.domain.sys.entity.pto.AlarmTypePto;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmTypeQuery;

/**
 * @author shanhuiming
 */
public interface SysAlarmTypeService {

    /**
     * 列表
     */
    Page<AlarmTypePto> list(AlarmTypeQuery query, long pageIndex, long pageSize);

    /**
     * 新增
     */
    void create(AlarmTypeCreate typeCreate);

    /**
     * 修改
     */
    void update(AlarmTypeUpdate typeUpdate);

    /**
     * 删除
     */
    void delete(Long id);
}
