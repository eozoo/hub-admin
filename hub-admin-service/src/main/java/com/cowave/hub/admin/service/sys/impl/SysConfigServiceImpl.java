package com.cowave.hub.admin.service.sys.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.biz.SysConfigBiz;
import com.cowave.hub.admin.domain.sys.entity.SysConfig;
import com.cowave.hub.admin.domain.sys.entity.command.ConfigCreate;
import com.cowave.hub.admin.domain.sys.entity.command.ConfigUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.ConfigStatusUpdate;
import com.cowave.hub.admin.domain.sys.entity.query.ConfigQuery;
import com.cowave.hub.admin.domain.sys.entity.vo.ConfigExportVo;
import com.cowave.hub.admin.domain.sys.repository.facade.SysConfigRepositoryFacade;
import com.cowave.hub.admin.service.sys.SysConfigService;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class SysConfigServiceImpl implements SysConfigService {
    private final SysConfigBiz configBiz;
    private final SysConfigRepositoryFacade configRepositoryFacade;

    @Override
    public Page<SysConfig> list(ConfigQuery query, long pageIndex, long pageSize) {
        return configRepositoryFacade.queryList(Access.tenantId(), query, pageIndex, pageSize);
    }

    @Override
    public SysConfig info(Integer id) {
        return configRepositoryFacade.queryById(Access.tenantId(), id);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void create(ConfigCreate configCreate) {
        SysConfig config = configCreate.newConfig();
        config.setTenantId(Access.tenantId());
        configBiz.create(config);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Integer> ids) {
        configBiz.delete(Access.tenantId(), ids);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(ConfigUpdate configUpdate) {
        SysConfig config = configUpdate.newConfig();
        config.setTenantId(Access.tenantId());
        config.setUpdateBy(Access.userAccount());
        config.setUpdateTime(Access.accessTime());
        configBiz.update(config);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateStatus(ConfigStatusUpdate statusUpdate) {
        SysConfig config = new SysConfig();
        config.setConfigId(statusUpdate.getConfigId());
        config.setStatus(statusUpdate.getStatus());
        config.setTenantId(Access.tenantId());
        config.setUpdateBy(Access.userAccount());
        config.setUpdateTime(Access.accessTime());
        configBiz.updateStatus(config);
    }

    @Override
    public List<ConfigExportVo> export(ConfigQuery query) {
        List<SysConfig> configs = configRepositoryFacade.queryExport(Access.tenantId(), query);
        return Collections.copyToList(configs, ConfigExportVo::fromConfig);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void reset() {
        configBiz.reset(Access.tenantId(), Access.userAccount(), Access.accessTime());
    }

    @Override
    public <T> T queryConfigValue(String configKey) {
        return configRepositoryFacade.queryConfigValue(Access.tenantId(), configKey);
    }
}
