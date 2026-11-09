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
package com.cowave.hub.admin.domain.notice.entity.bo;

import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;
import java.util.Set;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeDispatchBo {

    /**
     * 租户id
     */
    private Integer tenantId;

    /**
     * 类型编码
     */
    private String typeCode;

    /**
     * 发送渠道及选用模板
     */
    private Map<NoticeChannelType, String> channelTemplate = Map.of();

    /**
     * 接收目标，群渠道发送时可为空
     */
    private Set<NoticeRecipientBo> recipients = Set.of();

    /**
     * 公共模板变量
     */
    private Map<String, Object> variables = Map.of();
}
