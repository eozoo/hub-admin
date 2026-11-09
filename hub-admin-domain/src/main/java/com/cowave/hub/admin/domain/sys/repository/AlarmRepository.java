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
package com.cowave.hub.admin.domain.sys.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.sys.entity.SysAlarm;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmHandle;
import com.cowave.hub.admin.domain.sys.enums.AlarmStatus;
import com.cowave.hub.admin.domain.sys.repository.facade.AlarmRepositoryFacade;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface AlarmRepository extends AlarmRepositoryFacade, IService<SysAlarm> {

    /**
     * 删除
     */
    void deleteAlarms(Integer tenantId, List<Long> ids);

    /**
     * 删除处理记录
     */
    void deleteHandles(Integer tenantId, List<Long> ids);

    /**
     * 处理
     */
    boolean updateAlarm(SysAlarm alarm, AlarmStatus beforeStatus);

    /**
     * 新增处理记录
     */
    void createHandle(SysAlarmHandle handle);

    /**
     * 新增
     */
    int createAlarm(SysAlarm alarm);

    /**
     * 累计次数
     */
    boolean accumulateAlarm(SysAlarm alarm, AlarmStatus beforeStatus);
}
