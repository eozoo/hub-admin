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

import com.cowave.hub.admin.domain.sys.biz.DictBiz;
import com.cowave.hub.admin.domain.sys.entity.SysDict;
import com.cowave.hub.admin.domain.sys.entity.SysDictType;
import com.cowave.hub.admin.domain.sys.entity.dto.DictCodeDto;
import com.cowave.hub.admin.domain.sys.repository.DictRepository;
import com.cowave.hub.admin.domain.sys.repository.ModuleRepository;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.zoo.framework.helper.redis.dict.CustomValueParser;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.http.client.asserts.HttpHintException;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import com.cowave.zoo.framework.access.operation.OperationContext;
import com.cowave.zoo.tools.Converts;

import static com.cowave.hub.admin.domain.AdminRedisKeys.DICT_CODE;
import static com.cowave.hub.admin.domain.AdminRedisKeys.DICT_TYPE;
import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class DictBizImpl implements DictBiz {
    private final ModuleRepository moduleRepository;
    private final DictRepository dictRepository;
    private final CacheManager cacheManager;

    @Override
    public void createType(SysDictType type) {
        validType(type);
        dictRepository.createType(type);
        evictKeys(type.getTenantId(), List.of(type.getTypeCode()), List.of());
    }

    @Override
    public void updateType(SysDictType type) {
        SysDictType preType = dictRepository.queryTypeById(type.getTenantId(), type.getTypeId());
        if (preType == null) {
            return;
        }
        validType(type);
        OperationContext.prepareContent(preType);
        dictRepository.updateType(type);
        // 类型编码修改，需要迁移字典
        if (!Objects.equals(preType.getTypeCode(), type.getTypeCode())) {
            List<DictCodeDto> dictCodes = dictRepository.queryCodeListByType(type.getTenantId(), List.of(preType.getTypeCode()));
            dictRepository.updateDictTypeCode(type, preType.getTypeCode());
            // preType换到type，清除新字典编码可能存在的旧的空值
            for (DictCodeDto dictCode : dictCodes) {
                cacheManager.getCache(DICT_CODE).evict(
                        "tenant:" + type.getTenantId() + ":" + type.getTypeCode() + ":" + dictCode.getDictCode());
            }
            // 清除新/旧类型缓存，以及旧字典的缓存
            evictKeys(type.getTenantId(), List.of(preType.getTypeCode(), type.getTypeCode()), dictCodes);
        } else {
            // 类型编码没改，但是状态改了，那么也要清除对应的缓存
            List<DictCodeDto> dictCodes = preType.getStatus() != type.getStatus()
                    ? dictRepository.queryCodeListByType(type.getTenantId(), List.of(type.getTypeCode()))
                    : List.of();
            evictKeys(type.getTenantId(), List.of(type.getTypeCode()), dictCodes);
        }
    }

    @Override
    public void updateTypeStatus(SysDictType type) {
        SysDictType preType = dictRepository.queryTypeById(type.getTenantId(), type.getTypeId());
        if (preType == null) {
            return;
        }
        OperationContext.prepareContent(preType);
        dictRepository.updateTypeStatus(type);
        List<DictCodeDto> dictCodes = dictRepository.queryCodeListByType(type.getTenantId(), List.of(preType.getTypeCode()));
        evictKeys(type.getTenantId(), List.of(preType.getTypeCode()), dictCodes);
    }

    @Override
    public void deleteTypes(Integer tenantId, List<Integer> ids) {
        List<SysDictType> types = dictRepository.queryTypeByIdList(tenantId, ids);
        if (types.isEmpty()) {
            return;
        }
        List<Integer> typeIds = Collections.copyToList(types, SysDictType::getTypeId);
        List<String> typeCodes = Collections.copyToList(types, SysDictType::getTypeCode);
        List<DictCodeDto> dictCodes = dictRepository.queryCodeListByType(tenantId, typeCodes);
        OperationContext.prepareContent(types);
        // 删除类型和字典，清理缓存
        dictRepository.deleteDictsByTypes(tenantId, typeCodes);
        dictRepository.deleteTypes(tenantId, typeIds);
        evictKeys(tenantId, typeCodes, dictCodes);
    }

    @Override
    public void create(SysDict dict) {
        validDict(dict);
        dictRepository.save(dict);
        evictDicts(dict.getTenantId(), List.of(dict));
    }

    @Override
    public void update(SysDict dict) {
        SysDict preDict = dictRepository.queryDictById(dict.getTenantId(), dict.getDictId());
        if (preDict == null) {
            return;
        }
        validDict(dict);
        OperationContext.prepareContent(preDict);
        dictRepository.updateDict(dict);
        evictDicts(dict.getTenantId(), List.of(preDict, dict));
    }

    @Override
    public void delete(Integer tenantId, List<Long> ids) {
        List<SysDict> dicts = dictRepository.queryDictByIdList(tenantId, ids);
        OperationContext.prepareContent(dicts);
        dictRepository.deleteDicts(tenantId, ids);
        evictDicts(tenantId, dicts);
    }

    @Override
    public void updateStatus(SysDict dict) {
        SysDict preDict = dictRepository.queryDictById(dict.getTenantId(), dict.getDictId());
        if (preDict == null) {
            return;
        }
        OperationContext.prepareContent(Converts.copyProperties(preDict, SysDict.class));
        preDict.setStatus(dict.getStatus());
        if (preDict.getStatus() == EnableStatus.ENABLE && preDict.getIsDefault() == 1) {
            HttpAsserts.isFalse(dictRepository.defaultConflict(
                    preDict.getTenantId(), preDict.getTypeCode(), preDict.getDictId()),
                    BAD_REQUEST, "{admin.dict.default.conflict}");
        }
        dictRepository.updateStatus(dict);
        evictDicts(dict.getTenantId(), List.of(preDict));
    }

    private void evictDicts(Integer tenantId, List<SysDict> dicts) {
        List<String> typeCodes = dicts.stream().map(SysDict::getTypeCode).distinct().toList();
        List<DictCodeDto> dictCodes = Collections.copyToList(dicts, DictCodeDto::fromDict);
        evictKeys(tenantId, typeCodes, dictCodes);
    }

    private void evictKeys(Integer tenantId, List<String> typeCodes, List<DictCodeDto> dictCodes) {
        Cache typeCache = cacheManager.getCache(DICT_TYPE);
        for (String typeCode : typeCodes) {
            typeCache.evict("tenant:" + tenantId + ":" + typeCode);
        }
        for (DictCodeDto dictCode : dictCodes) {
            cacheManager.getCache(DICT_CODE).evict(
                    "tenant:" + tenantId + ":" + dictCode.getTypeCode() + ":" + dictCode.getDictCode());
        }
    }

    private void validType(SysDictType type) {
        // 系统租户才可以设置模板
        if (type.getIsTemplate() == 1) {
            HttpAsserts.equals(type.getTenantId(), 1, BAD_REQUEST, "{admin.dict.type.template.system}");
        }
        HttpAsserts.isFalse(dictRepository.typeCodeConflict(type.getTenantId(), type.getTypeCode(), type.getTypeId()),
                BAD_REQUEST, "{admin.dict.type.code.conflict}", type.getTypeCode());
        HttpAsserts.notNull(moduleRepository.queryByCode(type.getTenantId(), type.getModuleCode()),
                BAD_REQUEST, "{admin.dict.type.module.invalid}");
    }

    private void validDict(SysDict dict) {
        // 系统租户才可以设置模板
        if (dict.getIsTemplate() == 1) {
            HttpAsserts.equals(dict.getTenantId(), 1, BAD_REQUEST, "{admin.dict.template.system}");
        }
        // 字典值转换
        if ("custom".equals(dict.getValueType())) {
            HttpAsserts.notBlank(dict.getValueParser(), BAD_REQUEST, "{admin.dict.parser.null}");
        }
        try {
            CustomValueParser.getValue(dict.getDictValue(), dict.getValueType(), dict.getValueParser());
        } catch (IllegalArgumentException exception) {
            throw new HttpHintException(BAD_REQUEST, "{admin.dict.value.invalid}", dict.getDictCode());
        }
        // 类型和字典码检查
        HttpAsserts.notNull(dictRepository.queryTypeByCode(dict.getTenantId(), dict.getTypeCode()),
                BAD_REQUEST, "{admin.dict.type.not.exist}");
        HttpAsserts.isFalse(dictRepository.codeConflict(
                dict.getTenantId(), dict.getTypeCode(), dict.getDictCode(), dict.getDictId()),
                BAD_REQUEST, "{admin.dict.code.conflict}", dict.getDictCode());
        // 一个类型最多有一个启用的默认项
        if (dict.getStatus() == EnableStatus.ENABLE && dict.getIsDefault() == 1) {
            HttpAsserts.isFalse(dictRepository.defaultConflict(
                    dict.getTenantId(), dict.getTypeCode(), dict.getDictId()),
                    BAD_REQUEST, "{admin.dict.default.conflict}");
        }
    }
}
