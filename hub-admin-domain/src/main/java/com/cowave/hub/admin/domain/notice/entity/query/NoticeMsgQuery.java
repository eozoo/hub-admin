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
package com.cowave.hub.admin.domain.notice.entity.query;

import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.enums.NoticeReadStatus;
import com.cowave.hub.admin.domain.notice.enums.NoticeStatus;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeMsgQuery {

    /**
     * 类型id
     */
    private Long typeId;

    /**
     * 渠道类型
     */
    private NoticeChannelType channelType;

    /**
     * 消息状态
     */
    private NoticeStatus noticeStatus;

    /**
     * 消息是否删除
     */
    private Integer noticeDeleted;

    /**
     * 接收记录是否删除
     */
    private Integer deleteStatus;

    /**
     * 关键词
     */
    private String keyword;

    /**
     * 阅读状态
     */
    private NoticeReadStatus readStatus;
}
