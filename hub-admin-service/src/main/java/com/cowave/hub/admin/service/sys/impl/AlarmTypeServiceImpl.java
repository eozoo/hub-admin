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
import com.cowave.hub.admin.domain.sys.biz.AlarmTypeBiz;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmType;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTypeCreate;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTypeUpdate;
import com.cowave.hub.admin.domain.sys.entity.dto.AlarmTypeDto;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmTypeQuery;
import com.cowave.hub.admin.domain.sys.repository.facade.AlarmTypeRepositoryFacade;
import com.cowave.hub.admin.service.sys.AlarmTypeService;
import com.cowave.zoo.framework.access.Access;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class AlarmTypeServiceImpl implements AlarmTypeService {
    private final AlarmTypeBiz alarmTypeBiz;
    private final AlarmTypeRepositoryFacade alarmTypeRepositoryFacade;

    @Override
    public Page<AlarmTypeDto> list(AlarmTypeQuery query, long pageIndex, long pageSize) {
        return alarmTypeRepositoryFacade.queryList(Access.tenantId(), query, pageIndex, pageSize);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void create(AlarmTypeCreate typeCreate) {
        SysAlarmType type = typeCreate.newAlarmType();
        type.setTenantId(Access.tenantId());
        alarmTypeBiz.create(type);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(AlarmTypeUpdate typeUpdate) {
        SysAlarmType type = typeUpdate.newAlarmType();
        type.setTenantId(Access.tenantId());
        type.setUpdateBy(Access.userAccount());
        type.setUpdateTime(Access.accessTime());
        alarmTypeBiz.update(type);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(Long id) {
        alarmTypeBiz.delete(Access.tenantId(), id);
    }
}
