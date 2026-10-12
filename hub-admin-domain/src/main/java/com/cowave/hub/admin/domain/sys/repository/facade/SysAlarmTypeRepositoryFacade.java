package com.cowave.hub.admin.domain.sys.repository.facade;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmType;
import com.cowave.hub.admin.domain.sys.entity.pto.AlarmTypePto;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmTypeQuery;

/**
 * @author shanhuiming
 */
public interface SysAlarmTypeRepositoryFacade {

    /**
     * 列表
     */
    Page<AlarmTypePto> queryList(Integer tenantId, AlarmTypeQuery query, long pageIndex, long pageSize);

    /**
     * ID查询
     */
    SysAlarmType queryById(Long id);

    /**
     * 租户内ID查询
     */
    SysAlarmType queryById(Integer tenantId, Long id);

    /**
     * 编码查询
     */
    SysAlarmType queryByCode(Integer tenantId, String typeCode);

    /**
     * 是否存在引用模板的类型
     */
    boolean hasTemplate(Integer tenantId, Long templateId);

    /**
     * 编码冲突
     */
    boolean codeConflict(Integer tenantId, String typeCode, Long excludeId);
}
