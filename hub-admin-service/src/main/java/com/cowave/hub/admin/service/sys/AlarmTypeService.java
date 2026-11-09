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
package com.cowave.hub.admin.service.sys;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTypeCreate;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTypeUpdate;
import com.cowave.hub.admin.domain.sys.entity.dto.AlarmTypeDto;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmTypeQuery;

/**
 * @author shanhuiming
 */
public interface AlarmTypeService {

    /**
     * 列表
     */
    Page<AlarmTypeDto> list(AlarmTypeQuery query, long pageIndex, long pageSize);

    /**
     * 新增
     */
    void create(AlarmTypeCreate typeCreate);

    /**
     * 修改
     */
    void update(AlarmTypeUpdate typeUpdate);

    /**
     * 删除
     */
    void delete(Long id);
}
