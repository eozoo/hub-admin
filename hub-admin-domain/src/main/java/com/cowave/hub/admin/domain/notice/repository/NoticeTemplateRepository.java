package com.cowave.hub.admin.domain.notice.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTemplate;
import com.cowave.hub.admin.domain.notice.repository.facade.NoticeTemplateRepositoryFacade;

/**
 * @author shanhuiming
 */
public interface NoticeTemplateRepository extends NoticeTemplateRepositoryFacade, IService<SysNoticeTemplate> {

    /**
     * 修改
     */
    void updateTemplate(SysNoticeTemplate template);

    /**
     * 删除
     */
    void deleteTemplate(Integer tenantId, Long id);
}
