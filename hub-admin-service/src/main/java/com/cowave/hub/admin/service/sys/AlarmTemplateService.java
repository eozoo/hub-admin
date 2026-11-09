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
import com.cowave.hub.admin.domain.sys.entity.SysAlarmTemplate;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTemplateCreate;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTemplateUpdate;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmTemplateQuery;
import com.cowave.hub.admin.domain.sys.entity.vo.AlarmTemplateOptionVo;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface AlarmTemplateService {

    /**
     * 列表
     */
    Page<SysAlarmTemplate> list(AlarmTemplateQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    SysAlarmTemplate info(Long id);

    /**
     * 新增
     */
    void create(AlarmTemplateCreate templateCreate);

    /**
     * 修改
     */
    void update(AlarmTemplateUpdate templateUpdate);

    /**
     * 删除
     */
    void delete(Long id);

    /**
     * 模板选项
     */
    List<AlarmTemplateOptionVo> options(String keyword);

}

