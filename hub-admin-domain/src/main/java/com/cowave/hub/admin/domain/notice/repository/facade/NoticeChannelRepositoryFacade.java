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
package com.cowave.hub.admin.domain.notice.repository.facade;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeTypeChannel;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeChannel;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface NoticeChannelRepositoryFacade {

    /**
     * 渠道配置列表
     */
    List<SysNoticeChannel> queryList(Integer tenantId, Long typeId);

    /**
     * 按类型查询渠道
     */
    SysNoticeChannel queryByType(Integer tenantId, Long typeId, NoticeChannelType channelType);

    /**
     * 获取渠道策略
     */
    SysNoticeTypeChannel queryPolicy(Integer tenantId, Long typeId, NoticeChannelType channelType);
}
