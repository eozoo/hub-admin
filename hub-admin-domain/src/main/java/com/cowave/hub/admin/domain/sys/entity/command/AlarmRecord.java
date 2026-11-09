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
package com.cowave.hub.admin.domain.sys.entity.command;

import com.cowave.hub.admin.domain.sys.enums.AlarmLevel;
import com.fasterxml.jackson.annotation.JsonFormat;

import com.cowave.hub.admin.domain.sys.entity.SysAlarm;
import java.util.Date;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AlarmRecord {

    /**
     * 告警编码
     */
    private String alarmCode;

    /**
     * 租户ID
     */
    private Integer tenantId;

    /**
     * 告警类型ID
     */
    private Long typeId;

    /**
     * 告警类型编码
     */
    private String typeCode;

    /**
     * 告警级别
     */
    private AlarmLevel alarmLevel;

    /**
     * 来源类型
     */
    private String sourceType;

    /**
     * 来源标识
     */
    private String sourceId;

    /**
     * 来源名称
     */
    private String sourceName;

    /**
     * 告警描述
     */
    private String alarmDesc;

    /**
     * 扩展内容
     */
    private Map<String, Object> alarmContent;

    /**
     * 告警发生时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date occurTime;

    public SysAlarm newAlarm() {
        SysAlarm alarm = new SysAlarm();
        alarm.setAlarmCode(alarmCode);
        alarm.setTenantId(tenantId);
        alarm.setAlarmTypeId(typeId);
        alarm.setAlarmLevel(alarmLevel);
        alarm.setSourceType(sourceType);
        alarm.setSourceId(sourceId);
        alarm.setSourceName(sourceName);
        alarm.setAlarmDesc(alarmDesc);
        alarm.setAlarmContent(alarmContent);
        return alarm;
    }
}
