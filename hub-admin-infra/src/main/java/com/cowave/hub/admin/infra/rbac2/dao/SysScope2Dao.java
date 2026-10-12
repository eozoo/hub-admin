package com.cowave.hub.admin.infra.rbac2.dao;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.rbac2.entity.SysScope;
import com.cowave.hub.admin.domain.rbac2.repository.SysScopeRepository;
import com.cowave.hub.admin.infra.rbac2.mapper.SysScope2Mapper;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
public class SysScope2Dao extends ServiceImpl<SysScope2Mapper, SysScope> implements SysScopeRepository {

    @Override
    public List<SysScope> queryByIds(Integer tenantId, List<Integer> ids) {
        return ids.isEmpty() ? List.of() : lambdaQuery().eq(SysScope::getTenantId, tenantId)
                .in(SysScope::getScopeId, ids).list();
    }
}
