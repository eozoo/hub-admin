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

import com.cowave.hub.admin.domain.sys.biz.AlarmTypeBiz;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmType;
import com.cowave.hub.admin.domain.sys.repository.AlarmRepository;
import com.cowave.hub.admin.domain.sys.repository.AlarmTemplateRepository;
import com.cowave.hub.admin.domain.sys.repository.AlarmTypeRepository;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.Objects;
import com.cowave.zoo.framework.access.operation.OperationContext;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class AlarmTypeBizImpl implements AlarmTypeBiz {
    private final AlarmTemplateRepository alarmTemplateRepository;
    private final AlarmTypeRepository alarmTypeRepository;
    private final AlarmRepository alarmRepository;

    @Override
    public void create(SysAlarmType type) {
        // 内置类型
        HttpAsserts.isFalse("access_failed".equals(type.getTypeCode()),
                BAD_REQUEST, "{admin.alarm.type.builtin}");
        // 编码冲突
        HttpAsserts.isFalse(alarmTypeRepository.codeConflict(type.getTenantId(), type.getTypeCode(), type.getId()),
                BAD_REQUEST, "{admin.alarm.type.code.conflict}", type.getTypeCode());
        // 模板检查
        if (type.getTemplateId() != null) {
            HttpAsserts.notNull(alarmTemplateRepository.queryById(type.getTenantId(), type.getTemplateId()),
                    BAD_REQUEST, "{admin.alarm.template.not.exist}");
        }
        alarmTypeRepository.save(type);
    }

    @Override
    public void update(SysAlarmType type) {
        SysAlarmType preType = alarmTypeRepository.queryById(type.getTenantId(), type.getId());
        if (preType == null) {
            return;
        }
        if ("access_failed".equals(preType.getTypeCode())) {
            // 内置类型只允许修改普通属性
            type.setTypeCode(preType.getTypeCode());
            type.setTemplateId(preType.getTemplateId());
        } else {
            // 普通类型不能占用内置编码。
            HttpAsserts.isFalse("access_failed".equals(type.getTypeCode()),
                    BAD_REQUEST, "{admin.alarm.type.builtin}");
            // 模板检查
            if (type.getTemplateId() != null) {
                HttpAsserts.notNull(alarmTemplateRepository.queryById(type.getTenantId(), type.getTemplateId()),
                        BAD_REQUEST, "{admin.alarm.template.not.exist}");
            }
            if (!Objects.equals(preType.getTypeCode(), type.getTypeCode())) {
                HttpAsserts.isFalse(alarmTypeRepository.codeConflict(type.getTenantId(), type.getTypeCode(), type.getId()),
                        BAD_REQUEST, "{admin.alarm.type.code.conflict}", type.getTypeCode());
            }
        }
        OperationContext.prepareContent(preType);
        alarmTypeRepository.updateType(type);
    }

    @Override
    public void delete(Integer tenantId, Long id) {
        SysAlarmType preType = alarmTypeRepository.queryById(tenantId, id);
        if (preType == null) {
            return;
        }
        HttpAsserts.isFalse("access_failed".equals(preType.getTypeCode()),
                BAD_REQUEST, "{admin.alarm.type.builtin}");
        HttpAsserts.isFalse(alarmRepository.hasAlarms(tenantId, id),
                BAD_REQUEST, "{admin.alarm.type.has.alarm}");
        OperationContext.prepareContent(preType);
        alarmTypeRepository.deleteType(tenantId, id);
    }
}
