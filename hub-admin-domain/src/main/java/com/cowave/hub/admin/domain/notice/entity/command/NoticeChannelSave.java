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
package com.cowave.hub.admin.domain.notice.entity.command;

import com.cowave.zoo.framework.access.annotation.Sensitive;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeChannel;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeChannelSave {

    /**
     * 类型id
     */
    @NotNull(message = "{admin.notice.type.id.null}")
    private Long typeId;

    /**
     * 渠道类型
     */
    @NotNull(message = "{admin.notice.channel.type.null}")
    private NoticeChannelType channelType;

    /**
     * 启用状态
     */
    @NotNull(message = "{admin.notice.status.null}")
    private EnableStatus status;

    /**
     * 渠道配置
     */
    @Sensitive
    private Map<String, Object> configJson;

    public SysNoticeChannel newChannel() {
        SysNoticeChannel channel = new SysNoticeChannel();
        channel.setTypeId(typeId);
        channel.setChannelType(channelType);
        channel.setStatus(status);
        channel.setConfigJson(configJson);
        return channel;
    }
}
