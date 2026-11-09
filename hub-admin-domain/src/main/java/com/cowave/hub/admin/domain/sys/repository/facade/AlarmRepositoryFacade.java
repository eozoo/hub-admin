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
package com.cowave.hub.admin.domain.sys.repository.facade;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmHandle;
import com.cowave.hub.admin.domain.sys.entity.SysAlarm;
import com.cowave.hub.admin.domain.sys.entity.dto.AlarmDto;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmQuery;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface AlarmRepositoryFacade {

    /**
     * 列表
     */
    Page<AlarmDto> queryList(Integer tenantId, AlarmQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    AlarmDto queryById(Integer tenantId, Long id);

    /**
     * 处理记录
     */
    List<SysAlarmHandle> queryHandles(Integer tenantId, Long id);

    /**
     * 导出
     */
    List<AlarmDto> queryExport(Integer tenantId, AlarmQuery query);

    /**
     * 是否存在关联告警
     */
    boolean hasAlarms(Integer tenantId, Long id);

    /**
     * 同组查询
     */
    SysAlarm queryByGroup(Integer tenantId, Long typeId, String alarmCode);
}
