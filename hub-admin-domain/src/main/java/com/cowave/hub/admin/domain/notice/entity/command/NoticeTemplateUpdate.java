package com.cowave.hub.admin.domain.notice.entity.command;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeTemplate;
import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeTemplateUpdate extends NoticeTemplateCreate {

    /**
     * 模板ID
     */
    @NotNull(message = "{admin.notice.template.id.null}")
    private Long templateId;

    /**
     * 启用状态
     */
    @NotNull(message = "{admin.notice.status.null}")
    private EnableStatus status;

    @Override
    public SysNoticeTemplate newTemplate() {
        SysNoticeTemplate template = super.newTemplate();
        template.setTemplateId(templateId);
        template.setStatus(status);
        return template;
    }
}
