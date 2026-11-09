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
package com.cowave.hub.admin.domain.sys.entity.vo;

import com.cowave.hub.admin.domain.sys.entity.dto.AlarmDto;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.cowave.zoo.framework.support.excel.DateConverter;
import com.cowave.zoo.framework.support.excel.EnumValConverter;
import com.cowave.zoo.framework.support.excel.JsonConverter;
import com.cowave.hub.admin.domain.sys.enums.AlarmLevel;
import com.cowave.hub.admin.domain.sys.enums.AlarmStatus;
import java.util.Date;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
@ExcelIgnoreUnannotated
public class AlarmExportVo {

    /**
     * 告警ID
     */
    @ExcelProperty(value = "告警ID")
    private Long alarmId;

    /**
     * 告警类型
     */
    @ExcelProperty(value = "告警类型")
    private String typeName;

    /**
     * 级别
     */
    @ExcelProperty(value = "级别", converter = EnumValConverter.class)
    private AlarmLevel alarmLevel;

    /**
     * 告警次数
     */
    @ExcelProperty(value = "告警次数")
    private Integer alarmTimes;

    /**
     * 告警描述
     */
    @ExcelProperty(value = "告警描述")
    private String alarmDesc;

    /**
     * 首次告警时间
     */
    @ExcelProperty(value = "首次告警时间", converter = DateConverter.class)
    private Date firstTime;

    /**
     * 最近告警时间
     */
    @ExcelProperty(value = "最近告警时间", converter = DateConverter.class)
    private Date lastTime;

    /**
     * 告警状态
     */
    @ExcelProperty(value = "告警状态", converter = EnumValConverter.class)
    private AlarmStatus alarmStatus;

    /**
     * 处理时间
     */
    @ExcelProperty(value = "处理时间", converter = DateConverter.class)
    private Date resolveTime;

    /**
     * 处理意见
     */
    @ExcelProperty(value = "处理意见")
    private String resolveMsg;

    /**
     * 告警详情
     */
    @ExcelProperty(value = "告警详情", converter = JsonConverter.class)
    private Map<String, Object> alarmContent;

    public static AlarmExportVo fromAlarm(AlarmDto alarm) {
        AlarmExportVo vo = new AlarmExportVo();
        vo.setAlarmContent(alarm.getAlarmContent());
        vo.alarmId = alarm.getAlarmId();
        vo.typeName = alarm.getTypeName();
        vo.alarmLevel = alarm.getAlarmLevel();
        vo.alarmTimes = alarm.getAlarmTimes();
        vo.alarmDesc = alarm.getAlarmDesc();
        vo.firstTime = alarm.getFirstTime();
        vo.lastTime = alarm.getLastTime();
        vo.alarmStatus = alarm.getAlarmStatus();
        vo.resolveTime = alarm.getResolveTime();
        vo.resolveMsg = alarm.getResolveMsg();
        return vo;
    }
}
