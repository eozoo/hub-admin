package com.cowave.hub.admin.domain.sys.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmTemplate;
import com.cowave.hub.admin.domain.sys.repository.facade.SysAlarmTemplateRepositoryFacade;

/**
 * @author shanhuiming
 */
public interface SysAlarmTemplateRepository extends SysAlarmTemplateRepositoryFacade, IService<SysAlarmTemplate> {

    /**
     * 更新
     */
    boolean updateTemplate(SysAlarmTemplate template);

    /**
     * 删除
     */
    void deleteTemplate(Integer tenantId, Long id);
}

