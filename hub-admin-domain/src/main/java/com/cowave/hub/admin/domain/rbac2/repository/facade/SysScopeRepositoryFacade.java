package com.cowave.hub.admin.domain.rbac2.repository.facade;

import com.cowave.hub.admin.domain.rbac2.entity.SysScope;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysScopeRepositoryFacade {

    /**
     * 按id查询数据范围
     */
    List<SysScope> queryByIds(Integer tenantId, List<Integer> ids);
}
