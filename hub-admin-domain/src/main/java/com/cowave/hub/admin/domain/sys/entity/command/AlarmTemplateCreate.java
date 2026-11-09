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
package com.cowave.hub.admin.domain.sys.entity.command;

import com.cowave.hub.admin.domain.sys.entity.DetailSchema;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmTemplate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AlarmTemplateCreate {

    /**
     * 模板编码
     */
    @NotBlank(message = "{admin.alarm.template.code.null}")
    @Size(max = 128)
    private String templateCode;

    /**
     * 模板名称
     */
    @NotBlank(message = "{admin.alarm.template.name.null}")
    @Size(max = 128)
    private String templateName;

    /**
     * 模板配置
     */
    @Valid
    @NotNull(message = "{admin.alarm.template.schema.invalid}")
    private DetailSchema templateSchema;

    public SysAlarmTemplate newTemplate() {
        SysAlarmTemplate template = new SysAlarmTemplate();
        template.setTemplateCode(templateCode.trim());
        template.setTemplateName(templateName.trim());
        template.setTemplateSchema(templateSchema);
        return template;
    }
}

