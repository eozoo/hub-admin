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
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.sys.entity.SysAlarm;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmHandle;
import com.cowave.hub.admin.domain.sys.entity.dto.AlarmDto;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmQuery;
import com.cowave.hub.admin.domain.sys.enums.AlarmStatus;
import com.cowave.hub.admin.domain.sys.repository.AlarmRepository;
import com.cowave.hub.admin.infra.sys.mapper.AlarmMapper;
import com.cowave.hub.admin.infra.sys.mapper.AlarmHandleMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class AlarmDao extends ServiceImpl<AlarmMapper, SysAlarm> implements AlarmRepository {
    private final AlarmHandleMapper alarmHandleMapper;

    @Override
    public Page<AlarmDto> queryList(Integer tenantId, AlarmQuery query, long pageIndex, long pageSize) {
        return baseMapper.queryList(new Page<>(pageIndex, pageSize), new QueryWrapper<SysAlarm>()
                .eq("a.tenant_id", tenantId)
                .eq(query.getAlarmTypeId() != null, "a.alarm_type_id", query.getAlarmTypeId())
                .like(StringUtils.isNotBlank(query.getSourceName()), "a.source_name", query.getSourceName())
                .eq(StringUtils.isNotBlank(query.getSourceType()), "a.source_type", query.getSourceType())
                .eq(query.getAlarmStatus() != null, "a.alarm_status", query.getAlarmStatus())
                .eq(query.getAlarmLevel() != null, "a.alarm_level", query.getAlarmLevel())
                .ge(query.getBeginTime() != null, "a.first_time", query.getBeginTime())
                .le(query.getEndTime() != null, "a.first_time", query.getEndTime())
                .orderByDesc("a.alarm_level", "a.last_time", "a.alarm_id"));
    }

    @Override
    public AlarmDto queryById(Integer tenantId, Long id) {
        return baseMapper.queryById(tenantId, id);
    }

    @Override
    public List<SysAlarmHandle> queryHandles(Integer tenantId, Long id) {
        return alarmHandleMapper.selectList(new LambdaQueryWrapper<SysAlarmHandle>()
                .eq(SysAlarmHandle::getTenantId, tenantId)
                .eq(SysAlarmHandle::getAlarmId, id)
                .orderByAsc(SysAlarmHandle::getOperationTime, SysAlarmHandle::getId));
    }

    @Override
    public List<AlarmDto> queryExport(Integer tenantId, AlarmQuery query) {
        return baseMapper.queryExport(new QueryWrapper<SysAlarm>()
                .eq("a.tenant_id", tenantId)
                .eq(query.getAlarmTypeId() != null, "a.alarm_type_id", query.getAlarmTypeId())
                .like(StringUtils.isNotBlank(query.getSourceName()), "a.source_name", query.getSourceName())
                .eq(StringUtils.isNotBlank(query.getSourceType()), "a.source_type", query.getSourceType())
                .eq(query.getAlarmStatus() != null, "a.alarm_status", query.getAlarmStatus())
                .eq(query.getAlarmLevel() != null, "a.alarm_level", query.getAlarmLevel())
                .ge(query.getBeginTime() != null, "a.first_time", query.getBeginTime())
                .le(query.getEndTime() != null, "a.first_time", query.getEndTime())
                .orderByDesc("a.alarm_level", "a.last_time", "a.alarm_id"));
    }

    @Override
    public void deleteAlarms(Integer tenantId, List<Long> ids) {
        if (ids.isEmpty()) {
            return;
        }
        lambdaUpdate().eq(SysAlarm::getTenantId, tenantId).in(SysAlarm::getAlarmId, ids).remove();
    }

    @Override
    public void deleteHandles(Integer tenantId, List<Long> ids) {
        if (ids.isEmpty()) {
            return;
        }
        alarmHandleMapper.delete(new LambdaQueryWrapper<SysAlarmHandle>()
                .eq(SysAlarmHandle::getTenantId, tenantId).in(SysAlarmHandle::getAlarmId, ids));
    }

    @Override
    public boolean updateAlarm(SysAlarm alarm, AlarmStatus beforeStatus) {
        return lambdaUpdate()
                .eq(SysAlarm::getTenantId, alarm.getTenantId())
                .eq(SysAlarm::getAlarmId, alarm.getAlarmId())
                .eq(SysAlarm::getAlarmTimes, alarm.getAlarmTimes())
                .eq(SysAlarm::getAlarmStatus, beforeStatus)
                .set(SysAlarm::getAlarmStatus, alarm.getAlarmStatus())
                .set(SysAlarm::getResolveUser, alarm.getResolveUser())
                .set(SysAlarm::getResolveMsg, alarm.getResolveMsg())
                .set(SysAlarm::getResolveTime, alarm.getResolveTime())
                .update();
    }

    @Override
    public void createHandle(SysAlarmHandle handle) {
        alarmHandleMapper.insert(handle);
    }

    @Override
    public SysAlarm queryByGroup(Integer tenantId, Long typeId, String alarmCode) {
        return lambdaQuery().eq(SysAlarm::getTenantId, tenantId)
                .eq(SysAlarm::getAlarmTypeId, typeId)
                .eq(SysAlarm::getAlarmCode, alarmCode).one();
    }

    @Override
    public int createAlarm(SysAlarm alarm) {
        return baseMapper.createAlarm(alarm);
    }

    @Override
    public boolean accumulateAlarm(SysAlarm alarm, AlarmStatus beforeStatus) {
        LambdaUpdateChainWrapper<SysAlarm> update = lambdaUpdate()
                .eq(SysAlarm::getTenantId, alarm.getTenantId())
                .eq(SysAlarm::getAlarmId, alarm.getAlarmId())
                .eq(SysAlarm::getAlarmTimes, alarm.getAlarmTimes())
                .eq(SysAlarm::getAlarmStatus, beforeStatus)
                .setSql("alarm_times = alarm_times + 1")
                .set(SysAlarm::getAlarmLevel, alarm.getAlarmLevel())
                .set(SysAlarm::getSourceType, alarm.getSourceType())
                .set(SysAlarm::getSourceId, alarm.getSourceId())
                .set(SysAlarm::getSourceName, alarm.getSourceName())
                .set(SysAlarm::getAlarmDesc, alarm.getAlarmDesc())
                .set(SysAlarm::getAlarmContent, alarm.getAlarmContent(),
                        "typeHandler=com.cowave.zoo.framework.support.mybatis.handler.JsonObjectHandler")
                .set(SysAlarm::getFirstTime, alarm.getFirstTime())
                .set(SysAlarm::getLastTime, alarm.getLastTime());
        if (alarm.getAlarmStatus() != beforeStatus) {
            update.set(SysAlarm::getAlarmStatus, alarm.getAlarmStatus())
                    .set(SysAlarm::getResolveUser, null)
                    .set(SysAlarm::getResolveMsg, null)
                    .set(SysAlarm::getResolveTime, null);
        }
        return update.update();
    }

    @Override
    public boolean hasAlarms(Integer tenantId, Long id) {
        return lambdaQuery().eq(SysAlarm::getTenantId, tenantId).eq(SysAlarm::getAlarmTypeId, id).exists();
    }

}
