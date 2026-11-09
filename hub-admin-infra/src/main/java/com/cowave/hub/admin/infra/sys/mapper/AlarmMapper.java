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
import com.cowave.hub.admin.domain.sys.entity.SysAlarm;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.ResultMap;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.dto.AlarmDto;
import com.cowave.zoo.framework.support.mybatis.handler.JsonObjectHandler;
import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface AlarmMapper extends BaseMapper<SysAlarm> {

    /**
     * 列表
     */
    @Select("""
            select a.*, t.type_code, t.type_name, t.template_id
            from sys_alarm a
            left join sys_alarm_type t on t.id = a.alarm_type_id and t.tenant_id = a.tenant_id
            ${ew.customSqlSegment}
            """)
    @Results(id = "alarmDtoMap", value = {
            @Result(column = "alarm_id", property = "alarmId", id = true),
            @Result(column = "alarm_content", property = "alarmContent", typeHandler = JsonObjectHandler.class)
    })
    Page<AlarmDto> queryList(Page<AlarmDto> page, @Param(Constants.WRAPPER) Wrapper<SysAlarm> wrapper);

    /**
     * 详情
     */
    @Select("""
            select a.*, t.type_code, t.type_name, t.template_id
            from sys_alarm a
            left join sys_alarm_type t on t.id = a.alarm_type_id and t.tenant_id = a.tenant_id
            where a.tenant_id = #{tenantId} and a.alarm_id = #{id}
            """)
    @ResultMap("alarmDtoMap")
    AlarmDto queryById(@Param("tenantId") Integer tenantId, @Param("id") Long id);

    /**
     * 导出
     */
    @Select("""
            select a.*, t.type_code, t.type_name, t.template_id
            from sys_alarm a
            left join sys_alarm_type t on t.id = a.alarm_type_id and t.tenant_id = a.tenant_id
            ${ew.customSqlSegment}
            """)
    @ResultMap("alarmDtoMap")
    List<AlarmDto> queryExport(@Param(Constants.WRAPPER) Wrapper<SysAlarm> wrapper);

    /**
     * 新增
     */
    @Insert("""
            insert into sys_alarm (tenant_id, alarm_code, alarm_type_id, alarm_level, source_type, source_id,
                source_name, alarm_status, alarm_times, first_time, last_time, alarm_desc, alarm_content)
            values (#{tenantId}, #{alarmCode}, #{alarmTypeId}, #{alarmLevel}, #{sourceType}, #{sourceId},
                #{sourceName}, 0, 1, #{firstTime}, #{lastTime}, #{alarmDesc},
                #{alarmContent,typeHandler=com.cowave.zoo.framework.support.mybatis.handler.JsonObjectHandler})
            on conflict (tenant_id, alarm_type_id, alarm_code) do nothing
            """)
    @Options(useGeneratedKeys = true, keyProperty = "alarmId", keyColumn = "alarm_id")
    int createAlarm(SysAlarm alarm);
}
