package com.cowave.hub.admin.domain.notice.biz.impl;

import com.cowave.hub.admin.domain.notice.biz.NoticeTemplateBiz;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTemplate;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import com.cowave.hub.admin.domain.notice.repository.NoticeTemplateRepository;
import com.cowave.hub.admin.domain.notice.repository.NoticeTypeRepository;
import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.enums.NoticeContentFormat;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class NoticeTemplateBizImpl implements NoticeTemplateBiz {
    private final NoticeTemplateRepository templateRepository;
    private final NoticeTypeRepository typeRepository;

    @Override
    public void create(SysNoticeTemplate template) {
        validContent(template);
        SysNoticeType noticeType = typeRepository.queryById(template.getTenantId(), template.getTypeId());
        HttpAsserts.isTrue(noticeType != null && noticeType.getIsDeleted() == 0,
                BAD_REQUEST, "{admin.notice.type.not.exist}");
        HttpAsserts.isFalse(templateRepository.codeConflict(template.getTenantId(),
                        template.getTypeId(), template.getTemplateCode(), template.getTemplateId()),
                BAD_REQUEST, "{admin.notice.template.code.conflict}");
        templateRepository.save(template);
    }

    @Override
    public void update(SysNoticeTemplate template) {
        validContent(template);
        SysNoticeTemplate preTemplate = templateRepository.queryById(template.getTenantId(), template.getTemplateId());
        if (preTemplate == null) {
            return;
        }
        // 类型和渠道需要匹配
        HttpAsserts.equals(preTemplate.getTypeId(), template.getTypeId(),
                BAD_REQUEST, "{admin.notice.template.type.fixed}");
        HttpAsserts.equals(preTemplate.getChannelType(), template.getChannelType(),
                BAD_REQUEST, "{admin.notice.template.channel.mismatch}");
        // 编码冲突
        HttpAsserts.isFalse(templateRepository.codeConflict(template.getTenantId(),
                        template.getTypeId(), template.getTemplateCode(), template.getTemplateId()),
                BAD_REQUEST, "{admin.notice.template.code.conflict}");
        if (template.getStatus() == EnableStatus.ENABLE) {
            SysNoticeType noticeType = typeRepository.queryById(template.getTenantId(), template.getTypeId());
            HttpAsserts.isTrue(noticeType != null && noticeType.getIsDeleted() == 0,
                    BAD_REQUEST, "{admin.notice.type.not.exist}");
        }
        templateRepository.updateTemplate(template);
    }

    @Override
    public void delete(Integer tenantId, Long id) {
        templateRepository.deleteTemplate(tenantId, id);
    }

    private void validContent(SysNoticeTemplate template) {
        HttpAsserts.isTrue(template.getChannelType() != NoticeChannelType.SMS
                        && template.getChannelType().supportFormat(template.getContentFormat()),
                BAD_REQUEST, "{admin.notice.content.format.unsupported}");
        HttpAsserts.notBlank(template.getTitle(), BAD_REQUEST, "{admin.notice.template.title.null}");
        HttpAsserts.notBlank(template.getContent(), BAD_REQUEST, "{admin.notice.template.content.null}");
        if (template.getContentFormat() == NoticeContentFormat.CARD) {
            HttpAsserts.notBlank(template.getButtonText(), BAD_REQUEST, "{admin.notice.card.button.null}");
            HttpAsserts.notBlank(template.getButtonUrl(), BAD_REQUEST, "{admin.notice.card.url.null}");
        }
    }
}
