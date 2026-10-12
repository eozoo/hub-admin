package com.cowave.hub.admin.domain.sys.repository.facade;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysConfig;
import com.cowave.hub.admin.domain.sys.entity.query.ConfigQuery;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysConfigRepositoryFacade {

    /**
     * 列表
     */
    Page<SysConfig> queryList(Integer tenantId, ConfigQuery query, long pageIndex, long pageSize);

    /**
     * ID查询
     */
    SysConfig queryById(Integer tenantId, Integer id);

    /**
     * ID批量查询
     */
    List<SysConfig> queryByIds(Integer tenantId, List<Integer> ids);

    /**
     * 导出
     */
    List<SysConfig> queryExport(Integer tenantId, ConfigQuery query);

    /**
     * 查询配置值，tenantId不传认为是系统租户
     */
    <T> T queryConfigValue(Integer tenantId, String configKey);

    /**
     * 配置键冲突
     */
    boolean keyConflict(Integer tenantId, String configKey, Integer excludeId);
}
