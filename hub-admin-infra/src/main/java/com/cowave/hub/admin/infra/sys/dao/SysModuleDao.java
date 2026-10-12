package com.cowave.hub.admin.infra.sys.dao;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.sys.entity.SysModule;
import com.cowave.hub.admin.domain.sys.repository.SysModuleRepository;
import com.cowave.hub.admin.infra.sys.mapper.SysModuleMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
public class SysModuleDao extends ServiceImpl<SysModuleMapper, SysModule> implements SysModuleRepository {

    @Override
    public List<SysModule> queryList(Integer tenantId) {
        return lambdaQuery()
                .eq(SysModule::getTenantId, tenantId)
                .orderByAsc(SysModule::getModuleOrder)
                .orderByAsc(SysModule::getModuleId)
                .list();
    }

    @Override
    public SysModule queryByCode(Integer tenantId, String moduleCode) {
        return lambdaQuery().eq(SysModule::getTenantId, tenantId)
                .eq(SysModule::getModuleCode, moduleCode).one();
    }
}
