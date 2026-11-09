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

import com.cowave.hub.admin.domain.sys.entity.SysAlarmHandle;
import com.cowave.hub.admin.domain.sys.entity.DetailSchema;
import com.cowave.hub.admin.domain.sys.entity.dto.AlarmDto;
import com.cowave.zoo.tools.Converts;
import com.cowave.zoo.tools.Collections;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AlarmInfoVo extends AlarmDto {

    /**
     * 告警处理
     */
    private List<AlarmHandleVo> handles;

    /**
     * 解决人
     */
    private String resolveUserName;

    /**
     * 内容模板
     */
    private DetailSchema detailSchema;

    public static AlarmInfoVo fromAlarm(AlarmDto alarm, List<SysAlarmHandle> handles) {
        AlarmInfoVo vo = Converts.copyProperties(alarm, AlarmInfoVo.class);
        vo.setHandles(Collections.copyToList(handles, AlarmHandleVo::fromHandle));
        return vo;
    }
}
