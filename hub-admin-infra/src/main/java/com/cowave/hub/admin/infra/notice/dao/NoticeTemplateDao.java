package com.cowave.hub.admin.infra.notice.dao;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTemplate;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.repository.NoticeTemplateRepository;
import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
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
