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

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.sys.entity.SysDict;
import com.cowave.hub.admin.domain.sys.entity.SysDictType;
import com.cowave.hub.admin.domain.sys.entity.query.DictTypeQuery;
import com.cowave.hub.admin.domain.sys.entity.query.DictQuery;
import com.cowave.hub.admin.domain.sys.entity.dto.DictDto;
import com.cowave.hub.admin.domain.sys.entity.dto.DictCodeDto;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.sys.repository.DictRepository;
import com.cowave.hub.admin.infra.sys.mapper.DictMapper;
import com.cowave.hub.admin.infra.sys.mapper.DictTypeMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;
import org.springframework.cache.annotation.Cacheable;

import java.util.List;
import static com.cowave.hub.admin.domain.AdminRedisKeys.DICT_TYPE;
import static com.cowave.hub.admin.domain.AdminRedisKeys.DICT_CODE;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class DictDao extends ServiceImpl<DictMapper, SysDict> implements DictRepository {
    private final DictTypeMapper dictTypeMapper;

    @Override
    public Page<SysDictType> queryTypeList(Integer tenantId, DictTypeQuery query, long pageIndex, long pageSize) {
        return dictTypeMapper.selectPage(new Page<>(pageIndex, pageSize), new LambdaQueryWrapper<SysDictType>()
                .eq(SysDictType::getTenantId, tenantId)
                .eq(StringUtils.isNotBlank(query.getModuleCode()), SysDictType::getModuleCode, query.getModuleCode())
                .and(StringUtils.isNotBlank(query.getKeyword()), wrapper -> wrapper
                        .like(SysDictType::getTypeCode, query.getKeyword())
                        .or().like(SysDictType::getTypeName, query.getKeyword()))
                .eq(query.getStatus() != null, SysDictType::getStatus, query.getStatus())
                .orderByAsc(SysDictType::getModuleCode, SysDictType::getTypeId));
    }

    @Override
    public SysDictType queryTypeById(Integer tenantId, Integer id) {
        return dictTypeMapper.selectOne(new LambdaQueryWrapper<SysDictType>()
                .eq(SysDictType::getTenantId, tenantId).eq(SysDictType::getTypeId, id));
    }

    @Override
    public SysDictType queryTypeByCode(Integer tenantId, String typeCode) {
        return dictTypeMapper.selectOne(new LambdaQueryWrapper<SysDictType>()
                .eq(SysDictType::getTenantId, tenantId).eq(SysDictType::getTypeCode, typeCode));
    }

    @Override
    public List<SysDictType> queryTypeByIdList(Integer tenantId, List<Integer> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return dictTypeMapper.selectList(new LambdaQueryWrapper<SysDictType>()
                .eq(SysDictType::getTenantId, tenantId).in(SysDictType::getTypeId, ids));
    }

    @Override
    public Page<DictDto> queryDictList(Integer tenantId, DictQuery query, long pageIndex, long pageSize) {
        return baseMapper.queryList(new Page<>(pageIndex, pageSize), new QueryWrapper<SysDict>()
                .eq("d.tenant_id", tenantId)
                .eq(StringUtils.isNotBlank(query.getTypeCode()), "d.type_code", query.getTypeCode())
                .eq(StringUtils.isNotBlank(query.getModuleCode()), "t.module_code", query.getModuleCode())
                .and(StringUtils.isNotBlank(query.getKeyword()), wrapper -> wrapper
                        .like("d.dict_code", query.getKeyword()).or().like("d.dict_name", query.getKeyword()))
                .eq(query.getStatus() != null, "d.status", query.getStatus())
                .orderByAsc("d.type_code", "d.dict_order", "d.dict_id"));
    }

    @Cacheable(value = DICT_TYPE, key = "'tenant:' + #tenantId + ':' + #typeCode")
    @Override
    public List<SysDict> queryDictListByType(Integer tenantId, String typeCode) {
        return baseMapper.queryEnabledListByType(tenantId, typeCode);
    }

    @Override
    public DictDto queryDictById(Integer tenantId, Long id) {
        return baseMapper.queryById(tenantId, id);
    }

    @Cacheable(value = DICT_CODE, key = "'tenant:' + #tenantId + ':' + #typeCode + ':' + #dictCode")
    @Override
    public SysDict queryDictByCode(Integer tenantId, String typeCode, String dictCode) {
        return baseMapper.queryEnabledByCode(tenantId, typeCode, dictCode);
    }

    @Override
    public List<SysDict> queryDictByIdList(Integer tenantId, List<Long> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return lambdaQuery().eq(SysDict::getTenantId, tenantId).in(SysDict::getDictId, ids).list();
    }

    @Override
    public List<DictDto> queryDictExport(Integer tenantId, DictQuery query) {
        return baseMapper.queryExport(new QueryWrapper<SysDict>()
                .eq("d.tenant_id", tenantId)
                .eq(StringUtils.isNotBlank(query.getTypeCode()), "d.type_code", query.getTypeCode())
                .eq(StringUtils.isNotBlank(query.getModuleCode()), "t.module_code", query.getModuleCode())
                .and(StringUtils.isNotBlank(query.getKeyword()), wrapper -> wrapper
                        .like("d.dict_code", query.getKeyword()).or().like("d.dict_name", query.getKeyword()))
                .eq(query.getStatus() != null, "d.status", query.getStatus())
                .orderByAsc("d.type_code", "d.dict_order", "d.dict_id"));
    }

    @Override
    public List<DictCodeDto> queryCodeListByType(Integer tenantId, List<String> typeCodes) {
        if (typeCodes.isEmpty()) {
            return List.of();
        }
        return baseMapper.queryCodesByTypes(tenantId, typeCodes);
    }

    @Override
    public boolean typeCodeConflict(Integer tenantId, String typeCode, Integer excludeId) {
        return dictTypeMapper.exists(new LambdaQueryWrapper<SysDictType>()
                .eq(SysDictType::getTenantId, tenantId)
                .eq(SysDictType::getTypeCode, typeCode)
                .ne(excludeId != null, SysDictType::getTypeId, excludeId));
    }

    @Override
    public boolean codeConflict(Integer tenantId, String typeCode, String dictCode, Long excludeId) {
        return lambdaQuery().eq(SysDict::getTenantId, tenantId)
                .eq(SysDict::getTypeCode, typeCode)
                .eq(SysDict::getDictCode, dictCode)
                .ne(excludeId != null, SysDict::getDictId, excludeId).exists();
    }

    @Override
    public boolean defaultConflict(Integer tenantId, String typeCode, Long excludeId) {
        return lambdaQuery().eq(SysDict::getTenantId, tenantId)
                .eq(SysDict::getTypeCode, typeCode)
                .eq(SysDict::getIsDefault, 1).eq(SysDict::getStatus, EnableStatus.ENABLE)
                .ne(excludeId != null, SysDict::getDictId, excludeId).exists();
    }

    @Override
    public void createType(SysDictType type) {
        dictTypeMapper.insert(type);
    }

    @Override
    public void updateType(SysDictType type) {
        dictTypeMapper.update(null, new LambdaUpdateWrapper<SysDictType>()
                .eq(SysDictType::getTenantId, type.getTenantId())
                .eq(SysDictType::getTypeId, type.getTypeId())
                .set(SysDictType::getModuleCode, type.getModuleCode())
                .set(SysDictType::getTypeCode, type.getTypeCode())
                .set(SysDictType::getTypeName, type.getTypeName())
                .set(SysDictType::getStatus, type.getStatus())
                .set(SysDictType::getIsTemplate, type.getIsTemplate())
                .set(SysDictType::getRemark, type.getRemark())
                .set(SysDictType::getUpdateBy, type.getUpdateBy())
                .set(SysDictType::getUpdateTime, type.getUpdateTime()));
    }

    @Override
    public void updateDictTypeCode(SysDictType type, String preTypeCode) {
        lambdaUpdate().eq(SysDict::getTenantId, type.getTenantId())
                .eq(SysDict::getTypeCode, preTypeCode)
                .set(SysDict::getTypeCode, type.getTypeCode())
                .set(SysDict::getUpdateBy, type.getUpdateBy())
                .set(SysDict::getUpdateTime, type.getUpdateTime()).update();
    }

    @Override
    public void updateTypeStatus(SysDictType type) {
        dictTypeMapper.update(null, new LambdaUpdateWrapper<SysDictType>()
                .eq(SysDictType::getTenantId, type.getTenantId())
                .eq(SysDictType::getTypeId, type.getTypeId())
                .set(SysDictType::getStatus, type.getStatus())
                .set(SysDictType::getUpdateBy, type.getUpdateBy())
                .set(SysDictType::getUpdateTime, type.getUpdateTime()));
    }

    @Override
    public void deleteTypes(Integer tenantId, List<Integer> ids) {
        if (ids.isEmpty()) {
            return;
        }
        dictTypeMapper.delete(new LambdaQueryWrapper<SysDictType>()
                .eq(SysDictType::getTenantId, tenantId).in(SysDictType::getTypeId, ids));
    }

    @Override
    public void deleteDictsByTypes(Integer tenantId, List<String> typeCodes) {
        if (typeCodes.isEmpty()) {
            return;
        }
        lambdaUpdate().eq(SysDict::getTenantId, tenantId).in(SysDict::getTypeCode, typeCodes).remove();
    }

    @Override
    public void updateDict(SysDict dict) {
        lambdaUpdate().eq(SysDict::getTenantId, dict.getTenantId()).eq(SysDict::getDictId, dict.getDictId())
                .set(SysDict::getTypeCode, dict.getTypeCode())
                .set(SysDict::getDictCode, dict.getDictCode())
                .set(SysDict::getDictName, dict.getDictName())
                .set(SysDict::getDictValue, dict.getDictValue())
                .set(SysDict::getValueType, dict.getValueType())
                .set(SysDict::getValueParser, dict.getValueParser())
                .set(SysDict::getDictOrder, dict.getDictOrder())
                .set(SysDict::getIsDefault, dict.getIsDefault())
                .set(SysDict::getCss, dict.getCss())
                .set(SysDict::getStatus, dict.getStatus())
                .set(SysDict::getIsTemplate, dict.getIsTemplate())
                .set(SysDict::getRemark, dict.getRemark())
                .set(SysDict::getUpdateBy, dict.getUpdateBy())
                .set(SysDict::getUpdateTime, dict.getUpdateTime()).update();
    }

    @Override
    public void deleteDicts(Integer tenantId, List<Long> ids) {
        if (ids.isEmpty()) {
            return;
        }
        lambdaUpdate().eq(SysDict::getTenantId, tenantId).in(SysDict::getDictId, ids).remove();
    }

    @Override
    public void updateStatus(SysDict dict) {
        lambdaUpdate().eq(SysDict::getTenantId, dict.getTenantId())
                .eq(SysDict::getDictId, dict.getDictId())
                .set(SysDict::getStatus, dict.getStatus())
                .set(SysDict::getUpdateBy, dict.getUpdateBy())
                .set(SysDict::getUpdateTime, dict.getUpdateTime()).update();
    }
}
