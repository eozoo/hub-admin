package com.cowave.hub.admin.service.sys.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.biz.SysAlarmTemplateBiz;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmTemplate;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTemplateCreate;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTemplateUpdate;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmTemplateQuery;
import com.cowave.hub.admin.domain.sys.entity.vo.AlarmTemplateOptionVo;
import com.cowave.hub.admin.domain.sys.repository.facade.SysAlarmTemplateRepositoryFacade;
import com.cowave.hub.admin.service.sys.SysAlarmTemplateService;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class SysAlarmTemplateServiceImpl implements SysAlarmTemplateService {
    private final SysAlarmTemplateBiz alarmTemplateBiz;
    private final SysAlarmTemplateRepositoryFacade alarmTemplateRepositoryFacade;

    @Override
    public Page<SysAlarmTemplate> list(AlarmTemplateQuery query, long pageIndex, long pageSize) {
        return alarmTemplateRepositoryFacade.queryList(Access.tenantId(), query, pageIndex, pageSize);
    }

    @Override
    public SysAlarmTemplate info(Long id) {
        return alarmTemplateRepositoryFacade.queryById(Access.tenantId(), id);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void create(AlarmTemplateCreate templateCreate) {
        SysAlarmTemplate template = templateCreate.newTemplate();
        template.setTenantId(Access.tenantId());
        alarmTemplateBiz.create(template);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(AlarmTemplateUpdate templateUpdate) {
        SysAlarmTemplate template = templateUpdate.newTemplate();
        template.setTenantId(Access.tenantId());
        alarmTemplateBiz.update(template);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(Long id) {
        alarmTemplateBiz.delete(Access.tenantId(), id);
    }

    @Override
    public List<AlarmTemplateOptionVo> options(String keyword) {
        List<SysAlarmTemplate> templates =
                alarmTemplateRepositoryFacade.queryOptions(Access.tenantId(), keyword);
        return Collections.copyToList(templates, AlarmTemplateOptionVo::fromTemplate);
    }

}

