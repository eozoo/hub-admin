package com.cowave.hub.admin.infra.rbac2.dao;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.rbac2.entity.SysPost;
import com.cowave.hub.admin.domain.rbac2.repository.SysPostRepository;
import com.cowave.hub.admin.infra.rbac2.mapper.SysPost2Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
public class SysPost2Dao extends ServiceImpl<SysPost2Mapper, SysPost> implements SysPostRepository {

    @Override
    public List<SysPost> queryByIds(Integer tenantId, List<Integer> postIds) {
        if (postIds.isEmpty()) {
            return List.of();
        }
        return lambdaQuery()
                .select(SysPost::getPostId, SysPost::getPostName)
                .eq(SysPost::getTenantId, tenantId)
                .in(SysPost::getPostId, postIds)
                .list();
    }
}
