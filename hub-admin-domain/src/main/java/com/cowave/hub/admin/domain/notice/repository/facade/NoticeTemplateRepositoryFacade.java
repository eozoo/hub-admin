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

import com.cowave.hub.admin.domain.notice.entity.SysNoticeTemplate;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface NoticeTemplateRepositoryFacade {

    /**
     * 列表
     */
    List<SysNoticeTemplate> queryList(Integer tenantId, Long typeId, NoticeChannelType channelType);

    /**
     * 详情
     */
    SysNoticeTemplate queryById(Integer tenantId, Long id);

    /**
     * 编码冲突
     */
    boolean codeConflict(Integer tenantId, Long typeId, String templateCode, Long excludeId);

    /**
     * 按编码查询渠道启用模板
     */
    SysNoticeTemplate queryEnabledByCode(Integer tenantId, Long typeId, NoticeChannelType channelType, String templateCode);

}
