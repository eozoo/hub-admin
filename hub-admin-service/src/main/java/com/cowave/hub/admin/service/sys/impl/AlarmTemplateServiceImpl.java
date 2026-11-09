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
package com.cowave.hub.admin.service.sys.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.biz.AlarmTemplateBiz;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmTemplate;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTemplateCreate;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTemplateUpdate;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmTemplateQuery;
import com.cowave.hub.admin.domain.sys.entity.vo.AlarmTemplateOptionVo;
import com.cowave.hub.admin.domain.sys.repository.facade.AlarmTemplateRepositoryFacade;
import com.cowave.hub.admin.service.sys.AlarmTemplateService;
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
public class AlarmTemplateServiceImpl implements AlarmTemplateService {
    private final AlarmTemplateBiz alarmTemplateBiz;
    private final AlarmTemplateRepositoryFacade alarmTemplateRepositoryFacade;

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

