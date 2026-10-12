package com.cowave.hub.admin.service.notice.impl;

import com.cowave.hub.admin.domain.notice.biz.NoticeTemplateBiz;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTemplate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeTemplateCreate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeTemplateUpdate;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.repository.facade.NoticeTemplateRepositoryFacade;
import com.cowave.hub.admin.service.notice.NoticeTemplateService;
import com.cowave.zoo.framework.access.Access;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class NoticeTemplateServiceImpl implements NoticeTemplateService {
    private final NoticeTemplateRepositoryFacade templateRepositoryFacade;
    private final NoticeTemplateBiz templateBiz;

    @Override
    public List<SysNoticeTemplate> list(Long typeId, NoticeChannelType channelType) {
        return templateRepositoryFacade.queryList(Access.tenantId(), typeId, channelType);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void create(NoticeTemplateCreate templateCreate) {
        SysNoticeTemplate template = templateCreate.newTemplate();
        template.setTenantId(Access.tenantId());
        templateBiz.create(template);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(NoticeTemplateUpdate templateUpdate) {
        SysNoticeTemplate template = templateUpdate.newTemplate();
        template.setTenantId(Access.tenantId());
        template.setUpdateBy(Access.userAccount());
        template.setUpdateTime(Access.accessTime());
        templateBiz.update(template);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(Long id) {
        templateBiz.delete(Access.tenantId(), id);
    }
}
