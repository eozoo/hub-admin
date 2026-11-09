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
package com.cowave.hub.admin.service.notice;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeTemplate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeTemplateCreate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeTemplateUpdate;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface NoticeTemplateService {

    /**
     * 列表
     */
    List<SysNoticeTemplate> list(Long typeId, NoticeChannelType channelType);

    /**
     * 新增
     */
    void create(NoticeTemplateCreate templateCreate);

    /**
     * 修改
     */
    void update(NoticeTemplateUpdate templateUpdate);

    /**
     * 删除
     */
    void delete(Long id);
}
