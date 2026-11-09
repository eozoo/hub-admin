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

import jakarta.validation.constraints.*;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmHandle;
import com.cowave.hub.admin.domain.sys.enums.AlarmStatus;
import lombok.Getter;
import lombok.Setter;


/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AlarmHandle {

    /**
     * 告警主键
     */
    @NotNull(message = "{admin.alarm.id.null}")
    @Positive
    private Long id;

    /**
     * 目标状态
     */
    @NotNull(message = "{admin.alarm.status.null}")
    private AlarmStatus alarmStatus;

    /**
     * 处理说明
     */
    @Size(max = 500)
    private String handleMsg;

    public SysAlarmHandle newHandle() {
        SysAlarmHandle handle = new SysAlarmHandle();
        handle.setAlarmId(id);
        handle.setAfterStatus(alarmStatus);
        handle.setRemark(handleMsg);
        return handle;
    }
}
