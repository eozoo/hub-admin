package com.cowave.hub.admin.domain.sys.repository.facade;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmTemplate;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmTemplateQuery;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysAlarmTemplateRepositoryFacade {

    /**
     * 列表
     */
    Page<SysAlarmTemplate> queryList(Integer tenantId, AlarmTemplateQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    SysAlarmTemplate queryById(Integer tenantId, Long id);

    /**
     * 模板选项
     * 最多20条
     */
    List<SysAlarmTemplate> queryOptions(Integer tenantId, String keyword);

    /**
     * 编码冲突
     */
    boolean codeConflict(Integer tenantId, String templateCode, Long excludeId);
}

