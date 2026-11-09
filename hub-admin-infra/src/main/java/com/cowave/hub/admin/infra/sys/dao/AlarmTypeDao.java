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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmType;
import com.cowave.hub.admin.domain.sys.entity.dto.AlarmTypeDto;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmTypeQuery;
import com.cowave.hub.admin.domain.sys.repository.AlarmTypeRepository;
import com.cowave.hub.admin.infra.sys.mapper.AlarmTypeMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

/**
 * @author shanhuiming
 */
@Repository
public class AlarmTypeDao extends ServiceImpl<AlarmTypeMapper, SysAlarmType> implements AlarmTypeRepository {

    @Override
    public Page<AlarmTypeDto> queryList(Integer tenantId, AlarmTypeQuery query, long pageIndex, long pageSize) {
        return baseMapper.queryList(new Page<>(pageIndex, pageSize), new QueryWrapper<SysAlarmType>()
                .eq("t.tenant_id", tenantId)
                .like(StringUtils.isNotBlank(query.getTypeName()), "t.type_name", query.getTypeName())
                .like(StringUtils.isNotBlank(query.getTypeCode()), "t.type_code", query.getTypeCode())
                .eq(query.getStatus() != null, "t.status", query.getStatus())
                .orderByAsc("t.id"));
    }

    @Override
    public SysAlarmType queryById(Long id) {
        return getById(id);
    }

    @Override
    public SysAlarmType queryById(Integer tenantId, Long id) {
        return lambdaQuery().eq(SysAlarmType::getTenantId, tenantId)
                .eq(SysAlarmType::getId, id).one();
    }

    @Override
    public SysAlarmType queryByCode(Integer tenantId, String typeCode) {
        return lambdaQuery().eq(SysAlarmType::getTenantId, tenantId)
                .eq(SysAlarmType::getTypeCode, typeCode).one();
    }

    @Override
    public boolean hasTemplate(Integer tenantId, Long id) {
        return lambdaQuery().eq(SysAlarmType::getTenantId, tenantId).eq(SysAlarmType::getTemplateId, id).exists();
    }

    @Override
    public boolean codeConflict(Integer tenantId, String typeCode, Long excludeId) {
        return lambdaQuery().eq(SysAlarmType::getTenantId, tenantId)
                .eq(SysAlarmType::getTypeCode, typeCode)
                .ne(excludeId != null, SysAlarmType::getId, excludeId).exists();
    }

    @Override
    public void updateType(SysAlarmType type) {
        lambdaUpdate().eq(SysAlarmType::getTenantId, type.getTenantId())
                .eq(SysAlarmType::getId, type.getId())
                .set(SysAlarmType::getTypeCode, type.getTypeCode())
                .set(SysAlarmType::getTypeName, type.getTypeName())
                .set(SysAlarmType::getTemplateId, type.getTemplateId())
                .set(SysAlarmType::getDefaultLevel, type.getDefaultLevel())
                .set(SysAlarmType::getStatus, type.getStatus())
                .set(SysAlarmType::getDescription, type.getDescription())
                .set(SysAlarmType::getUpdateBy, type.getUpdateBy())
                .set(SysAlarmType::getUpdateTime, type.getUpdateTime()).update();
    }

    @Override
    public void deleteType(Integer tenantId, Long id) {
        lambdaUpdate().eq(SysAlarmType::getTenantId, tenantId).eq(SysAlarmType::getId, id).remove();
    }

}
