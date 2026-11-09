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
package com.cowave.hub.admin.infra.notice.dao;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTemplate;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.repository.NoticeTemplateRepository;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.infra.notice.mapper.NoticeTemplateMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
public class NoticeTemplateDao extends ServiceImpl<NoticeTemplateMapper, SysNoticeTemplate> implements NoticeTemplateRepository {

    @Override
    public List<SysNoticeTemplate> queryList(Integer tenantId, Long typeId, NoticeChannelType channelType) {
        return lambdaQuery().eq(SysNoticeTemplate::getTenantId, tenantId)
                .eq(SysNoticeTemplate::getTypeId, typeId)
                .eq(SysNoticeTemplate::getChannelType, channelType)
                .eq(SysNoticeTemplate::getIsDeleted, 0)
                .orderByAsc(SysNoticeTemplate::getTemplateId).list();
    }

    @Override
    public SysNoticeTemplate queryById(Integer tenantId, Long id) {
        return lambdaQuery().eq(SysNoticeTemplate::getTenantId, tenantId)
                .eq(SysNoticeTemplate::getTemplateId, id)
                .eq(SysNoticeTemplate::getIsDeleted, 0).one();
    }

    @Override
    public boolean codeConflict(Integer tenantId, Long typeId, String templateCode, Long excludeId) {
        return lambdaQuery().eq(SysNoticeTemplate::getTenantId, tenantId)
                .eq(SysNoticeTemplate::getTypeId, typeId)
                .eq(SysNoticeTemplate::getTemplateCode, templateCode)
                .eq(SysNoticeTemplate::getIsDeleted, 0)
                .ne(excludeId != null, SysNoticeTemplate::getTemplateId, excludeId).exists();
    }

    @Override
    public void updateTemplate(SysNoticeTemplate template) {
        lambdaUpdate().eq(SysNoticeTemplate::getTenantId, template.getTenantId())
                .eq(SysNoticeTemplate::getTemplateId, template.getTemplateId())
                .eq(SysNoticeTemplate::getIsDeleted, 0)
                .set(SysNoticeTemplate::getTemplateCode, template.getTemplateCode())
                .set(SysNoticeTemplate::getTitle, template.getTitle())
                .set(SysNoticeTemplate::getContent, template.getContent())
                .set(SysNoticeTemplate::getButtonText, template.getButtonText())
                .set(SysNoticeTemplate::getButtonUrl, template.getButtonUrl())
                .set(SysNoticeTemplate::getContentFormat, template.getContentFormat())
                .set(SysNoticeTemplate::getChannelType, template.getChannelType())
                .set(SysNoticeTemplate::getStatus, template.getStatus())
                .set(SysNoticeTemplate::getUpdateBy, template.getUpdateBy())
                .set(SysNoticeTemplate::getUpdateTime, template.getUpdateTime()).update();
    }

    @Override
    public void deleteTemplate(Integer tenantId, Long id) {
        lambdaUpdate().eq(SysNoticeTemplate::getTenantId, tenantId)
                .eq(SysNoticeTemplate::getTemplateId, id)
                .set(SysNoticeTemplate::getIsDeleted, 1).update();
    }

    @Override
    public SysNoticeTemplate queryEnabledByCode(Integer tenantId, Long typeId, NoticeChannelType channelType, String templateCode) {
        return lambdaQuery().eq(SysNoticeTemplate::getTenantId, tenantId)
                .eq(SysNoticeTemplate::getTypeId, typeId)
                .eq(SysNoticeTemplate::getChannelType, channelType)
                .eq(SysNoticeTemplate::getTemplateCode, templateCode)
                .eq(SysNoticeTemplate::getStatus, EnableStatus.ENABLE)
                .eq(SysNoticeTemplate::getIsDeleted, 0).one();
    }

}
