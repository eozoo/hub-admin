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
package com.cowave.hub.admin.domain.notice.biz.impl;

import com.cowave.hub.admin.domain.notice.biz.NoticeTemplateBiz;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTemplate;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import com.cowave.hub.admin.domain.notice.repository.NoticeTemplateRepository;
import com.cowave.hub.admin.domain.notice.repository.NoticeTypeRepository;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.enums.NoticeContentFormat;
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
        if (!Objects.equals(preTemplate.getTemplateCode(), template.getTemplateCode())) {
            HttpAsserts.isFalse(templateRepository.codeConflict(template.getTenantId(),
                            template.getTypeId(), template.getTemplateCode(), template.getTemplateId()),
                    BAD_REQUEST, "{admin.notice.template.code.conflict}");
        }
        if (template.getStatus() == EnableStatus.ENABLE) {
            SysNoticeType noticeType = typeRepository.queryById(template.getTenantId(), template.getTypeId());
            HttpAsserts.isTrue(noticeType != null && noticeType.getIsDeleted() == 0,
                    BAD_REQUEST, "{admin.notice.type.not.exist}");
        }
        OperationContext.prepareContent(preTemplate);
        templateRepository.updateTemplate(template);
    }

    @Override
    public void delete(Integer tenantId, Long id) {
        SysNoticeTemplate preTemplate = templateRepository.queryById(tenantId, id);
        if (preTemplate == null) {
            return;
        }
        OperationContext.prepareContent(preTemplate);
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
