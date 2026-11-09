/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0.txt
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and limitations under the License.
 */
package com.cowave.hub.admin.infra.sys.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.sys.entity.SysConfig;
import com.cowave.hub.admin.domain.sys.entity.query.ConfigQuery;
import com.cowave.hub.admin.domain.sys.repository.ConfigRepository;
import com.cowave.hub.admin.infra.sys.mapper.ConfigMapper;
import com.cowave.zoo.framework.helper.redis.dict.CustomValueParser;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

import static com.cowave.hub.admin.domain.AdminRedisKeys.CONFIG_KEY;

/**
 * @author shanhuiming
 */
@Repository
public class ConfigDao extends ServiceImpl<ConfigMapper, SysConfig> implements ConfigRepository {

    @Override
    public Page<SysConfig> queryList(Integer tenantId, ConfigQuery query, long pageIndex, long pageSize) {
        return lambdaQuery()
                .eq(SysConfig::getTenantId, tenantId)
                .and(StringUtils.isNotBlank(query.getKeyword()), wrapper -> wrapper
                        .like(SysConfig::getConfigName, query.getKeyword())
                        .or().like(SysConfig::getConfigKey, query.getKeyword()))
                .eq(query.getStatus() != null, SysConfig::getStatus, query.getStatus())
                .ge(query.getBeginTime() != null, SysConfig::getCreateTime, query.getBeginTime())
                .le(query.getEndTime() != null, SysConfig::getCreateTime, query.getEndTime())
                .orderByAsc(SysConfig::getConfigId).page(new Page<>(pageIndex, pageSize));
    }

    @Override
    public SysConfig queryById(Integer tenantId, Integer id) {
        return lambdaQuery().eq(SysConfig::getTenantId, tenantId).eq(SysConfig::getConfigId, id).one();
    }

    @Override
    public List<SysConfig> queryByIds(Integer tenantId, List<Integer> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return lambdaQuery().eq(SysConfig::getTenantId, tenantId).in(SysConfig::getConfigId, ids).list();
    }

    @Override
    public List<SysConfig> queryExport(Integer tenantId, ConfigQuery query) {
        return lambdaQuery()
                .eq(SysConfig::getTenantId, tenantId)
                .and(StringUtils.isNotBlank(query.getKeyword()), wrapper -> wrapper
                        .like(SysConfig::getConfigName, query.getKeyword())
                        .or().like(SysConfig::getConfigKey, query.getKeyword()))
                .eq(query.getStatus() != null, SysConfig::getStatus, query.getStatus())
                .ge(query.getBeginTime() != null, SysConfig::getCreateTime, query.getBeginTime())
                .le(query.getEndTime() != null, SysConfig::getCreateTime, query.getEndTime())
                .orderByAsc(SysConfig::getConfigId).list();
    }

    @Override
    public boolean keyConflict(Integer tenantId, String configKey, Integer excludeId) {
        return lambdaQuery()
                .eq(SysConfig::getTenantId, tenantId)
                .eq(SysConfig::getConfigKey, configKey)
                .ne(excludeId != null, SysConfig::getConfigId, excludeId)
                .exists();
    }

    @Override
    public void deleteConfigs(Integer tenantId, List<Integer> ids) {
        if (ids.isEmpty()) {
            return;
        }
        lambdaUpdate().eq(SysConfig::getTenantId, tenantId).in(SysConfig::getConfigId, ids).remove();
    }

    @Override
    public void updateConfig(SysConfig config) {
        lambdaUpdate()
                .eq(SysConfig::getTenantId, config.getTenantId())
                .eq(SysConfig::getConfigId, config.getConfigId())
                .set(SysConfig::getConfigName, config.getConfigName())
                .set(SysConfig::getConfigKey, config.getConfigKey())
                .set(SysConfig::getConfigValue, config.getConfigValue())
                .set(SysConfig::getValueType, config.getValueType())
                .set(SysConfig::getValueParser, config.getValueParser())
                .set(SysConfig::getIsDefault, config.getIsDefault())
                .set(SysConfig::getIsTemplate, config.getIsTemplate())
                .set(SysConfig::getStatus, config.getStatus())
                .set(SysConfig::getRemark, config.getRemark())
                .set(SysConfig::getUpdateBy, config.getUpdateBy())
                .set(SysConfig::getUpdateTime, config.getUpdateTime())
                .update();
    }

    @Override
    public void updateStatus(SysConfig config) {
        lambdaUpdate()
                .eq(SysConfig::getTenantId, config.getTenantId())
                .eq(SysConfig::getConfigId, config.getConfigId())
                .set(SysConfig::getStatus, config.getStatus())
                .set(SysConfig::getUpdateBy, config.getUpdateBy())
                .set(SysConfig::getUpdateTime, config.getUpdateTime())
                .update();
    }

    @Override
    public void resetTenantConfig(Integer tenantId, String operator, Date operationTime) {
        baseMapper.resetTenantConfig(tenantId, operator, operationTime);
    }

    @Cacheable(value = CONFIG_KEY, key = "'tenant:' + (#tenantId == null ? 1 : #tenantId) + ':' + #configKey")
    @Override
    public <T> T queryConfigValue(Integer tenantId, String configKey) {
        SysConfig config = lambdaQuery()
                .eq(SysConfig::getTenantId, tenantId == null ? 1 : tenantId)
                .eq(SysConfig::getConfigKey, configKey)
                .eq(SysConfig::getStatus, EnableStatus.ENABLE)
                .one();
        return config == null ? null : (T) CustomValueParser.getValue(config.getConfigValue(), config.getValueType(), config.getValueParser());
    }
}
