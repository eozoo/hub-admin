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

import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.sys.biz.AlarmBiz;
import com.cowave.hub.admin.domain.sys.entity.SysAlarm;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmHandle;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmType;
import com.cowave.hub.admin.domain.sys.enums.AlarmAction;
import com.cowave.hub.admin.domain.sys.enums.AlarmHandleType;
import com.cowave.hub.admin.domain.sys.enums.AlarmStatus;
import com.cowave.hub.admin.domain.sys.repository.AlarmRepository;
import com.cowave.hub.admin.domain.sys.repository.AlarmTypeRepository;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;
import static com.cowave.zoo.http.client.constants.HttpCode.CONFLICT;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class AlarmBizImpl implements AlarmBiz {
    private final AlarmRepository alarmRepository;
    private final AlarmTypeRepository alarmTypeRepository;

    @Override
    public void delete(Integer tenantId, List<Long> ids) {
        alarmRepository.deleteAlarms(tenantId, ids);
        alarmRepository.deleteHandles(tenantId, ids);
    }

    @Override
    public void handle(SysAlarmHandle handle) {
        AlarmStatus target = handle.getAfterStatus();
        // 不存在或状态未变化
        SysAlarm alarm = alarmRepository.queryById(handle.getTenantId(), handle.getAlarmId());
        if (alarm == null || alarm.getAlarmStatus() == target) {
            return;
        }

        // 保存处理前的状态和累计次数快照（已解决改为未解决时，记为重新打开）
        AlarmStatus before = alarm.getAlarmStatus();
        handle.setAlarmTimes(alarm.getAlarmTimes());
        handle.setBeforeStatus(before);
        AlarmAction action = switch (target) {
            case UNRESOLVED -> before == AlarmStatus.RESOLVED ? AlarmAction.REOPEN : AlarmAction.UNRESOLVED;
            case FALSE_POSITIVE -> AlarmAction.FALSE_POSITIVE;
            case PENDING -> AlarmAction.PENDING;
            case RESOLVED -> AlarmAction.RESOLVE;
        };
        handle.setAction(action);
        alarm.setAlarmStatus(target);
        // 非解决状态，清空解决信息
        boolean resolved = target == AlarmStatus.RESOLVED;
        alarm.setResolveUser(resolved ? handle.getHandleUser() : null);
        alarm.setResolveMsg(resolved ? handle.getRemark() : null);
        alarm.setResolveTime(resolved ? handle.getOperationTime() : null);
        // 条件更新（避免并发冲突）
        boolean updated = alarmRepository.updateAlarm(alarm, before);
        HttpAsserts.isTrue(updated, CONFLICT, "{admin.alarm.changed}");
        // 添加处理记录
        alarmRepository.createHandle(handle);
    }

    @Override
    public void record(SysAlarm alarm, String typeCode, Date occurTime) {
        Date operationTime = new Date();
        HttpAsserts.notBlank(alarm.getAlarmCode(), BAD_REQUEST, "{admin.alarm.code.null}");
        if (alarm.getAlarmTypeId() == null) {
            HttpAsserts.notNull(alarm.getTenantId(), BAD_REQUEST, "{admin.alarm.tenant.null}");
            HttpAsserts.notBlank(typeCode, BAD_REQUEST, "{admin.alarm.type.code.null}");
        }
        // 告警类型，租户根据类型获取
        SysAlarmType type = alarm.getAlarmTypeId() == null
                ? alarmTypeRepository.queryByCode(alarm.getTenantId(), typeCode)
                : alarmTypeRepository.queryById(alarm.getAlarmTypeId());
        HttpAsserts.notNull(type, BAD_REQUEST, "{admin.alarm.type.not.exist}");
        HttpAsserts.equals(type.getStatus(), EnableStatus.ENABLE, BAD_REQUEST, "{admin.alarm.type.disabled}");
        alarm.setTenantId(type.getTenantId());
        alarm.setAlarmTypeId(type.getId());
        if (alarm.getAlarmLevel() == null) {
            alarm.setAlarmLevel(type.getDefaultLevel());
        }
        // 重复告警，累计次数
        while (true) {
            SysAlarm preAlarm = alarmRepository.queryByGroup(alarm.getTenantId(), alarm.getAlarmTypeId(), alarm.getAlarmCode());
            // 尝试新增
            if (preAlarm == null) {
                alarm.setFirstTime(occurTime);
                alarm.setLastTime(occurTime);
                alarm.setAlarmId(null);
                int created = alarmRepository.createAlarm(alarm);
                if (created == 0) {
                    continue;
                }
                // 首次上报记录
                alarm.setAlarmTimes(1);
                createAutoHandle(alarm, null, AlarmAction.CREATE, operationTime);
                return;
            }

            // 已经存在告警记录，如果状态是已解决则重新打开（解决时间在发生时间之前）
            AlarmStatus before = preAlarm.getAlarmStatus();
            boolean reopened = before == AlarmStatus.RESOLVED && occurTime.after(preAlarm.getResolveTime());
            if (reopened) {
                preAlarm.reopen();
            }
            // 按occurTime取最新告警的内容更新
            if (!occurTime.before(preAlarm.getLastTime())) {
                preAlarm.setAlarmLevel(alarm.getAlarmLevel());
                preAlarm.setSourceType(alarm.getSourceType());
                preAlarm.setSourceId(alarm.getSourceId());
                preAlarm.setSourceName(alarm.getSourceName());
                preAlarm.setAlarmDesc(alarm.getAlarmDesc());
                preAlarm.setAlarmContent(alarm.getAlarmContent());
                preAlarm.setLastTime(occurTime);
            }
            // 防止上报延迟问题
            if (occurTime.before(preAlarm.getFirstTime())) {
                preAlarm.setFirstTime(occurTime);
            }
            // 累计次数
            boolean accumulated = alarmRepository.accumulateAlarm(preAlarm, before);
            if (!accumulated) {
                continue;
            }
            // 重新打开处理记录
            preAlarm.setAlarmTimes(preAlarm.getAlarmTimes() + 1);
            if (reopened) {
                createAutoHandle(preAlarm, before, AlarmAction.REOPEN, operationTime);
            }
            return;
        }
    }

    private void createAutoHandle(SysAlarm alarm, AlarmStatus before, AlarmAction action, Date operationTime) {
        SysAlarmHandle handle = new SysAlarmHandle();
        handle.setTenantId(alarm.getTenantId());
        handle.setAlarmId(alarm.getAlarmId());
        handle.setAlarmTimes(alarm.getAlarmTimes());
        handle.setAction(action);
        handle.setBeforeStatus(before);
        handle.setAfterStatus(AlarmStatus.UNRESOLVED);
        handle.setHandleType(AlarmHandleType.AUTO);
        handle.setOperator("system");
        handle.setOperationTime(operationTime);
        alarmRepository.createHandle(handle);
    }
}
