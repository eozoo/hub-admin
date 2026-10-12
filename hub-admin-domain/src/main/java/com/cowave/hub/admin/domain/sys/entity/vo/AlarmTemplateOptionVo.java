package com.cowave.hub.admin.domain.sys.entity.vo;

import com.cowave.hub.admin.domain.sys.entity.SysAlarmTemplate;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author shanhuiming
 */
@Getter
@AllArgsConstructor
public class AlarmTemplateOptionVo {

    /**
     * 模板ID
     */
    private Long id;

    /**
     * 模板名称
     */
    private String templateName;

    public static AlarmTemplateOptionVo fromTemplate(SysAlarmTemplate template) {
        return new AlarmTemplateOptionVo(template.getId(), template.getTemplateName());
    }
}

