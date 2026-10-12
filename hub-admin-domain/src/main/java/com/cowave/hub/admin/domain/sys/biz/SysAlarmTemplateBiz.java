package com.cowave.hub.admin.domain.sys.biz;

import com.cowave.hub.admin.domain.sys.entity.SysAlarmTemplate;

/**
 * @author shanhuiming
 */
public interface SysAlarmTemplateBiz {

    /**
     * 新增
     */
    void create(SysAlarmTemplate template);

    /**
     * 修改
     */
    void update(SysAlarmTemplate template);

    /**
     * 删除
     */
    void delete(Integer tenantId, Long id);
}

