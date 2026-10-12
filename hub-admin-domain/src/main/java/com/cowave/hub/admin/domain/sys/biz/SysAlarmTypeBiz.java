package com.cowave.hub.admin.domain.sys.biz;

import com.cowave.hub.admin.domain.sys.entity.SysAlarmType;

/**
 * @author shanhuiming
 */
public interface SysAlarmTypeBiz {

    /**
     * 新增
     */
    void create(SysAlarmType type);

    /**
     * 修改
     */
    void update(SysAlarmType type);

    /**
     * 删除
     */
    void delete(Integer tenantId, Long id);
}
