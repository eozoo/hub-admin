package com.cowave.hub.admin.domain.sys.repository.facade;

import com.cowave.hub.admin.domain.sys.entity.SysModule;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysModuleRepositoryFacade {

    /**
     * 模块列表
     */
    List<SysModule> queryList(Integer tenantId);

    /**
     * 编码查询
     */
    SysModule queryByCode(Integer tenantId, String moduleCode);
}
