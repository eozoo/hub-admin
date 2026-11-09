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
package com.cowave.hub.admin.domain.sys.biz.impl;

import com.cowave.hub.admin.domain.sys.biz.ConfigBiz;
import com.cowave.hub.admin.domain.sys.entity.SysConfig;
import com.cowave.hub.admin.domain.sys.repository.ConfigRepository;
import com.cowave.zoo.framework.helper.redis.dict.CustomValueParser;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.http.client.asserts.HttpHintException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Arrays;
import java.util.Objects;

import static com.cowave.hub.admin.domain.AdminRedisKeys.CONFIG_KEY;
import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class ConfigBizImpl implements ConfigBiz {
    private final ConfigRepository configRepository;
    private final CacheManager cacheManager;

    @Override
    public void create(SysConfig config) {
        validConfig(config);
        HttpAsserts.isFalse(configRepository.keyConflict(
                config.getTenantId(), config.getConfigKey(), config.getConfigId()),
                BAD_REQUEST, "{admin.config.key.conflict}", config.getConfigKey());
        configRepository.save(config);
        evictConfigKeys(config.getTenantId(), config.getConfigKey());
    }

    @Override
    public void delete(Integer tenantId, List<Integer> ids) {
        List<SysConfig> configs = configRepository.queryByIds(tenantId, ids);
        configRepository.deleteConfigs(tenantId, ids);
        String[] keys = configs.stream().map(SysConfig::getConfigKey).toArray(String[]::new);
        evictConfigKeys(tenantId, keys);
    }

    @Override
    public void update(SysConfig config) {
        SysConfig preConfig = configRepository.queryById(config.getTenantId(), config.getConfigId());
        if (preConfig == null) {
            return;
        }
        validConfig(config);
        if (!Objects.equals(preConfig.getConfigKey(), config.getConfigKey())) {
            HttpAsserts.isFalse(configRepository.keyConflict(
                    config.getTenantId(), config.getConfigKey(), config.getConfigId()),
                    BAD_REQUEST, "{admin.config.key.conflict}", config.getConfigKey());
        }
        configRepository.updateConfig(config);
        evictConfigKeys(config.getTenantId(), preConfig.getConfigKey(), config.getConfigKey());
    }

    @Override
    public void updateStatus(SysConfig config) {
        SysConfig preConfig = configRepository.queryById(config.getTenantId(), config.getConfigId());
        if (preConfig == null) {
            return;
        }
        configRepository.updateStatus(config);
        evictConfigKeys(config.getTenantId(), preConfig.getConfigKey());
    }

    @CacheEvict(value = CONFIG_KEY, allEntries = true)
    @Override
    public void reset(Integer tenantId, String operator, Date operationTime) {
        configRepository.resetTenantConfig(tenantId, operator, operationTime);
    }

    private void evictConfigKeys(Integer tenantId, String... keys) {
        Cache cache = cacheManager.getCache(CONFIG_KEY);
        for (String key : Arrays.stream(keys).distinct().toList()) {
            cache.evict("tenant:" + tenantId + ":" + key);
        }
    }

    private void validConfig(SysConfig config) {
        // 系统租户才能设置模板
        if (config.getIsTemplate() == 1) {
            HttpAsserts.equals(config.getTenantId(), 1, BAD_REQUEST, "{admin.config.template.system}");
        }
        // 自定义值类型需要设置转换器
        if ("custom".equals(config.getValueType())) {
            HttpAsserts.notBlank(config.getValueParser(), BAD_REQUEST, "{admin.config.parser.null}");
        }
        // 转换配置值
        try {
            CustomValueParser.getValue(config.getConfigValue(), config.getValueType(), config.getValueParser());
        } catch (IllegalArgumentException exception) {
            throw new HttpHintException(BAD_REQUEST, "{admin.config.value.invalid}", config.getConfigKey());
        }
    }

}
