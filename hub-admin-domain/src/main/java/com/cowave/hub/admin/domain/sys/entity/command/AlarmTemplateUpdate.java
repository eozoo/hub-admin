package com.cowave.hub.admin.domain.sys.entity.command;

import com.cowave.hub.admin.domain.sys.entity.SysAlarmTemplate;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AlarmTemplateUpdate extends AlarmTemplateCreate {

    /**
     * 模板ID
     */
    @NotNull(message = "{admin.alarm.template.id.null}")
    @Positive
    private Long id;

    @Override
    public SysAlarmTemplate newTemplate() {
        SysAlarmTemplate template = super.newTemplate();
        template.setId(id);
        return template;
    }
}

