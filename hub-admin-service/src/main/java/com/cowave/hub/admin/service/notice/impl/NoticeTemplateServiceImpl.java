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
