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
package com.cowave.hub.admin.domain.sys.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.cowave.hub.admin.domain.sys.enums.AlarmAction;
import com.cowave.hub.admin.domain.sys.enums.AlarmHandleType;
import com.cowave.hub.admin.domain.sys.enums.AlarmStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 告警处理记录
 *
 * @author shanhuiming
 */
@Getter
@Setter
public class SysAlarmHandle {

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 租户
     */
    private Integer tenantId;

    /**
     * 告警id
     */
    private Long alarmId;

    /**
     * 此次状态变化时的累计发生次数
     */
    private Integer alarmTimes;

    /**
     * 变化动作
     */
    private AlarmAction action;

    /**
     * 变更前状态
     */
    private AlarmStatus beforeStatus;

    /**
     * 变更后状态
     */
    private AlarmStatus afterStatus;

    /**
     * 处理方式
     */
    private AlarmHandleType handleType;

    /**
     * 操作人账号，自动操作为system
     */
    private String operator;

    /**
     * 操作用户id
     */
    private Integer handleUser;

    /**
     * 操作时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date operationTime;

    /**
     * 处理说明
     */
    private String remark;
}
