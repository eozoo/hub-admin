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
import com.cowave.hub.admin.domain.sys.biz.AlarmBiz;
import com.cowave.hub.admin.domain.sys.entity.SysAlarm;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.repository.facade.UserRepositoryFacade;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmHandle;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmHandle;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmRecord;
import com.cowave.hub.admin.domain.sys.entity.dto.AlarmDto;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmQuery;
import com.cowave.hub.admin.domain.sys.entity.vo.AlarmExportVo;
import com.cowave.hub.admin.domain.sys.entity.vo.AlarmInfoVo;
import com.cowave.hub.admin.domain.sys.entity.vo.AlarmHandleVo;
import com.cowave.hub.admin.domain.sys.enums.AlarmHandleType;
import com.cowave.hub.admin.domain.sys.repository.facade.AlarmRepositoryFacade;
import com.cowave.hub.admin.domain.sys.repository.facade.AlarmTemplateRepositoryFacade;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmTemplate;
import com.cowave.hub.admin.service.sys.AlarmService;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class AlarmServiceImpl implements AlarmService {
    private final AlarmBiz alarmBiz;
    private final AlarmRepositoryFacade alarmRepositoryFacade;
    private final AlarmTemplateRepositoryFacade alarmTemplateRepositoryFacade;
    private final UserRepositoryFacade userRepositoryFacade;

    @Override
    public Page<AlarmDto> list(AlarmQuery query, long pageIndex, long pageSize) {
        return alarmRepositoryFacade.queryList(Access.tenantId(), query, pageIndex, pageSize);
    }

    @Override
    public AlarmInfoVo info(Long id) {
        Integer tenantId = Access.tenantId();
        AlarmDto alarm = alarmRepositoryFacade.queryById(tenantId, id);
        if (alarm == null) {
            return null;
        }
        // 处理记录
        List<SysAlarmHandle> handles = alarmRepositoryFacade.queryHandles(tenantId, id);
        AlarmInfoVo infoVo = AlarmInfoVo.fromAlarm(alarm, handles);
        List<Integer> userIds = new ArrayList<>();
        if (alarm.getResolveUser() != null) {
            userIds.add(alarm.getResolveUser());
        }
        for (SysAlarmHandle handle : handles) {
            if (handle.getHandleUser() != null && !userIds.contains(handle.getHandleUser())) {
                userIds.add(handle.getHandleUser());
            }
        }
        // 获取用户名称
        Map<Integer, String> userNames = new HashMap<>();
        for (SysUser user : userRepositoryFacade.queryAccountsByIds(userIds)) {
            userNames.put(user.getUserId(), user.getUserName());
        }
        infoVo.setResolveUserName(userNames.get(alarm.getResolveUser()));
        for (AlarmHandleVo handle : infoVo.getHandles()) {
            handle.setOperatorName(StringUtils.defaultIfBlank(userNames.get(handle.getHandleUser()), handle.getOperator()));
        }
        // 告警详情模板
        if (alarm.getTemplateId() != null && !"access_failed".equals(alarm.getTypeCode())) {
            SysAlarmTemplate template = alarmTemplateRepositoryFacade.queryById(tenantId, alarm.getTemplateId());
            if (template != null) {
                infoVo.setDetailSchema(template.getTemplateSchema());
            }
        }
        return infoVo;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Long> ids) {
        alarmBiz.delete(Access.tenantId(), ids);
    }

    @Override
    public List<AlarmExportVo> export(AlarmQuery query) {
        List<AlarmDto> alarms = alarmRepositoryFacade.queryExport(Access.tenantId(), query);
        return Collections.copyToList(alarms, AlarmExportVo::fromAlarm);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void handle(AlarmHandle alarmHandle) {
        SysAlarmHandle handle = alarmHandle.newHandle();
        handle.setTenantId(Access.tenantId());
        handle.setHandleUser(Access.userId());
        handle.setOperator(Access.userAccount());
        handle.setOperationTime(Access.accessTime());
        handle.setHandleType(AlarmHandleType.MANUAL);
        alarmBiz.handle(handle);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void record(AlarmRecord alarmRecord) {
        SysAlarm alarm = alarmRecord.newAlarm();
        Date now = new Date();
        alarm.setSourceType(StringUtils.defaultIfBlank(alarm.getSourceType(), "system"));
        Date occurTime = alarmRecord.getOccurTime() == null ? now : alarmRecord.getOccurTime();
        alarm.setAlarmContent(alarm.getAlarmContent() == null ? Map.of() : alarm.getAlarmContent());
        alarmBiz.record(alarm, alarmRecord.getTypeCode(), occurTime);
    }
}
