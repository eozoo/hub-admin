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
package com.cowave.hub.admin.infra.sys.dao;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmTemplate;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmTemplateQuery;
import com.cowave.hub.admin.domain.sys.repository.AlarmTemplateRepository;
import com.cowave.hub.admin.infra.sys.mapper.AlarmTemplateMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
public class AlarmTemplateDao extends ServiceImpl<AlarmTemplateMapper, SysAlarmTemplate> implements AlarmTemplateRepository {

    @Override
    public Page<SysAlarmTemplate> queryList(Integer tenantId, AlarmTemplateQuery query, long pageIndex, long pageSize) {
        return lambdaQuery().eq(SysAlarmTemplate::getTenantId, tenantId)
                .like(StringUtils.isNotBlank(query.getTemplateName()), SysAlarmTemplate::getTemplateName, query.getTemplateName())
                .orderByDesc(SysAlarmTemplate::getId).page(new Page<>(pageIndex, pageSize));
    }

    @Override
    public SysAlarmTemplate queryById(Integer tenantId, Long id) {
        return lambdaQuery().eq(SysAlarmTemplate::getTenantId, tenantId)
                .eq(SysAlarmTemplate::getId, id).one();
    }

    @Override
    public List<SysAlarmTemplate> queryOptions(Integer tenantId, String keyword) {
        return lambdaQuery().eq(SysAlarmTemplate::getTenantId, tenantId)
                .like(StringUtils.isNotBlank(keyword), SysAlarmTemplate::getTemplateName, keyword)
                .orderByAsc(SysAlarmTemplate::getId).last("LIMIT 20").list();
    }

    @Override
    public boolean codeConflict(Integer tenantId, String templateCode, Long excludeId) {
        return lambdaQuery().eq(SysAlarmTemplate::getTenantId, tenantId)
                .eq(SysAlarmTemplate::getTemplateCode, templateCode)
                .ne(excludeId != null, SysAlarmTemplate::getId, excludeId).exists();
    }

    @Override
    public boolean updateTemplate(SysAlarmTemplate template) {
        return update(template, new LambdaUpdateWrapper<SysAlarmTemplate>()
                .eq(SysAlarmTemplate::getTenantId, template.getTenantId())
                .eq(SysAlarmTemplate::getId, template.getId()));
    }

    @Override
    public void deleteTemplate(Integer tenantId, Long id) {
        lambdaUpdate().eq(SysAlarmTemplate::getTenantId, tenantId).eq(SysAlarmTemplate::getId, id).remove();
    }

}

