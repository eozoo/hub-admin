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
import com.cowave.hub.admin.domain.sys.entity.SysAlarmType;
import com.cowave.hub.admin.domain.sys.entity.dto.AlarmTypeDto;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmTypeQuery;

/**
 * @author shanhuiming
 */
public interface AlarmTypeRepositoryFacade {

    /**
     * 列表
     */
    Page<AlarmTypeDto> queryList(Integer tenantId, AlarmTypeQuery query, long pageIndex, long pageSize);

    /**
     * ID查询
     */
    SysAlarmType queryById(Long id);

    /**
     * 租户内ID查询
     */
    SysAlarmType queryById(Integer tenantId, Long id);

    /**
     * 编码查询
     */
    SysAlarmType queryByCode(Integer tenantId, String typeCode);

    /**
     * 是否存在引用模板的类型
     */
    boolean hasTemplate(Integer tenantId, Long templateId);

    /**
     * 编码冲突
     */
    boolean codeConflict(Integer tenantId, String typeCode, Long excludeId);
}
