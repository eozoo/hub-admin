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

import com.cowave.hub.admin.domain.sys.biz.AlarmTemplateBiz;
import com.cowave.hub.admin.domain.sys.entity.DetailSchema;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmTemplate;
import com.cowave.hub.admin.domain.sys.repository.AlarmTemplateRepository;
import com.cowave.hub.admin.domain.sys.repository.AlarmTypeRepository;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.Objects;
import com.cowave.zoo.framework.access.operation.OperationContext;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class AlarmTemplateBizImpl implements AlarmTemplateBiz {
    private final AlarmTemplateRepository alarmTemplateRepository;
    private final AlarmTypeRepository alarmTypeRepository;

    @Override
    public void create(SysAlarmTemplate template) {
        HttpAsserts.isFalse("request-error".equals(template.getTemplateCode()),
                BAD_REQUEST, "{admin.alarm.template.builtin}");
        validTemplate(template);
        alarmTemplateRepository.save(template);
    }

    @Override
    public void update(SysAlarmTemplate template) {
        HttpAsserts.isFalse("request-error".equals(template.getTemplateCode())
                || (Objects.equals(template.getTenantId(), 1) && Objects.equals(template.getId(), 1L)),
                BAD_REQUEST, "{admin.alarm.template.builtin}");
        validTemplate(template);
        SysAlarmTemplate preTemplate = alarmTemplateRepository.queryById(template.getTenantId(), template.getId());
        if (preTemplate == null) {
            return;
        }
        OperationContext.prepareContent(preTemplate);
        alarmTemplateRepository.updateTemplate(template);
    }

    @Override
    public void delete(Integer tenantId, Long id) {
        // 内置模板
        HttpAsserts.isFalse(Objects.equals(tenantId, 1) && Objects.equals(id, 1L),
                BAD_REQUEST, "{admin.alarm.template.builtin}");
        // 模板被引用
        HttpAsserts.isFalse(alarmTypeRepository.hasTemplate(tenantId, id),
                BAD_REQUEST, "{admin.alarm.template.referenced}");
        SysAlarmTemplate preTemplate = alarmTemplateRepository.queryById(tenantId, id);
        if (preTemplate == null) {
            return;
        }
        OperationContext.prepareContent(preTemplate);
        alarmTemplateRepository.deleteTemplate(tenantId, id);
    }

    private void validTemplate(SysAlarmTemplate template) {
        for (DetailSchema.Section section : template.getTemplateSchema().getSections()) {
            for (DetailSchema.Field field : section.getFields()) {
                // 字段占用的列数不能超过所在分组的总列数，避免布局溢出。
                HttpAsserts.isTrue(field.getSpan() <= section.getColumns(),
                        BAD_REQUEST, "{admin.alarm.template.schema.invalid}");
                // 路径按点分段读取数据，禁止访问原型相关属性。
                boolean validPath = Arrays.stream(field.getPath().split("\\."))
                        .noneMatch(segment -> Set.of("__proto__", "prototype", "constructor").contains(segment));
                HttpAsserts.isTrue(validPath, BAD_REQUEST, "{admin.alarm.template.schema.invalid}");
                // 同一字段的映射值必须唯一，避免一个值对应多种展示文字或颜色。
                Set<String> values = new HashSet<>();
                if (field.getMappings() != null) {
                    for (DetailSchema.Mapping mapping : field.getMappings()) {
                        boolean unique = values.add(mapping.getValue());
                        HttpAsserts.isTrue(unique, BAD_REQUEST, "{admin.alarm.template.schema.invalid}");
                    }
                }
            }
        }
        // 编码冲突
        HttpAsserts.isFalse(alarmTemplateRepository.codeConflict(
                template.getTenantId(), template.getTemplateCode(), template.getId()),
                BAD_REQUEST, "{admin.alarm.template.code.conflict}");
    }
}

