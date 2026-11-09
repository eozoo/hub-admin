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
import com.cowave.hub.admin.domain.sys.entity.command.AlarmHandle;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmRecord;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmQuery;
import com.cowave.hub.admin.domain.sys.entity.dto.AlarmDto;
import com.cowave.hub.admin.domain.sys.entity.vo.AlarmInfoVo;
import com.cowave.hub.admin.domain.sys.entity.vo.AlarmExportVo;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface AlarmService {

    /**
     * 列表
     */
    Page<AlarmDto> list(AlarmQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    AlarmInfoVo info(Long id);

    /**
     * 删除
     */
    void delete(List<Long> ids);

    /**
     * 导出
     */
    List<AlarmExportVo> export(AlarmQuery query);

    /**
     * 处理
     */
    void handle(AlarmHandle alarmHandle);

    /**
     * 记录
     */
    void record(AlarmRecord alarmRecord);
}
