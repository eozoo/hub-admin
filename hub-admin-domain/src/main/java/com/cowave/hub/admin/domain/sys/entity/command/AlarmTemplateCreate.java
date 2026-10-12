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

