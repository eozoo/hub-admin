package com.cowave.hub.admin.domain.rbac2.repository.facade;

import com.cowave.hub.admin.domain.rbac2.entity.SysPost;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysPostRepositoryFacade {

    /**
     * 按ID批量查询租户岗位
     */
    List<SysPost> queryByIds(Integer tenantId, List<Integer> postIds);
}
