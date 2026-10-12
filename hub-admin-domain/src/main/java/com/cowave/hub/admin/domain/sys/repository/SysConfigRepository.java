package com.cowave.hub.admin.domain.sys.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.sys.entity.SysConfig;
import com.cowave.hub.admin.domain.sys.repository.facade.SysConfigRepositoryFacade;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysConfigRepository extends SysConfigRepositoryFacade, IService<SysConfig> {

    /**
     * 删除
     */
    void deleteConfigs(Integer tenantId, List<Integer> ids);

    /**
     * 修改
     */
    void updateConfig(SysConfig config);

    /**
     * 修改状态
     */
    void updateStatus(SysConfig config);

    /**
     * 重置
     */
    void resetTenantConfig(Integer tenantId, String operator, Date operationTime);
}
