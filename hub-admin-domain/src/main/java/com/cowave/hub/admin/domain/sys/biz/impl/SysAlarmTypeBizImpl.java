package com.cowave.hub.admin.domain.sys.biz.impl;

import com.cowave.hub.admin.domain.sys.biz.SysAlarmTypeBiz;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmType;
import com.cowave.hub.admin.domain.sys.repository.SysAlarmRepository;
import com.cowave.hub.admin.domain.sys.repository.SysAlarmTemplateRepository;
import com.cowave.hub.admin.domain.sys.repository.SysAlarmTypeRepository;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class SysAlarmTypeBizImpl implements SysAlarmTypeBiz {
    private final SysAlarmTemplateRepository alarmTemplateRepository;
    private final SysAlarmTypeRepository alarmTypeRepository;
    private final SysAlarmRepository alarmRepository;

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
            HttpAsserts.isFalse(alarmTypeRepository.codeConflict(type.getTenantId(), type.getTypeCode(), type.getId()),
                    BAD_REQUEST, "{admin.alarm.type.code.conflict}", type.getTypeCode());
        }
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
        alarmTypeRepository.deleteType(tenantId, id);
    }
}
