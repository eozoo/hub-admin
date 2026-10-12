package com.cowave.hub.admin.domain.rbac2.repository.facade;

import com.cowave.hub.admin.domain.rbac2.entity.SysPost;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysPostRepositoryFacade {

    /**
     * ID批量查询岗位名称
     */
    List<SysPost> queryByIds(Integer tenantId, List<Integer> postIds);
}
