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
package com.cowave.hub.admin.infra.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmType;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.dto.AlarmTypeDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author shanhuiming
 */
@Mapper
public interface AlarmTypeMapper extends BaseMapper<SysAlarmType> {

    /**
     * 列表
     */
    @Select("""
            select t.*, d.template_name
            from sys_alarm_type t
            left join sys_alarm_template d on d.id = t.template_id and d.tenant_id = t.tenant_id
            ${ew.customSqlSegment}
            """)
    Page<AlarmTypeDto> queryList(Page<AlarmTypeDto> page, @Param(Constants.WRAPPER) Wrapper<SysAlarmType> wrapper);
}

