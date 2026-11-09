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
package com.cowave.hub.admin.domain.notice.biz;

import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.entity.SysNotice;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTypeChannel;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeMsg;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeComment;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeReaction;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserNameDto;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface NoticeBiz {

    /**
     * 新增
     */
    void add(SysNotice notice);

    /**
     * 删除
     */
    void delete(SysNotice notice);

    /**
     * 修改
     */
    void update(SysNotice notice);

    /**
     * 发布
     */
    List<UserNameDto> publish(SysNotice notice, String publishUser, Date publishTime);

    /**
     * 互动开关
     */
    void updateInteraction(SysNotice notice);

    /**
     * 阅读消息
     */
    void msgRead(Integer tenantId, Integer userId, Long noticeId, Date time, NoticeChannelType channelType);

    /**
     * 删除消息
     */
    void msgDelete(Integer tenantId, Integer userId, Long msgId, Date time, NoticeChannelType channelType);

    /**
     * 新增评论
     */
    void commentAdd(SysNotice notice, SysNoticeComment comment, Long parentId);

    /**
     * 删除评论
     */
    void commentDelete(SysNotice notice, SysNoticeComment comment, Integer userId);

    /**
     * 评论置顶
     */
    void commentPin(SysNotice notice, SysNoticeComment comment, Integer userId);

    /**
     * 修改评价
     */
    void react(SysNotice notice, SysNoticeReaction preReaction, SysNoticeReaction reaction);

    /**
     * 保存消息和接收记录
     */
    boolean saveMessage(SysNotice notice, List<SysNoticeMsg> messages);

    /**
     * 开始重试
     */
    boolean beginRetry(SysNoticeMsg message, SysNoticeTypeChannel policy, Date time);

    /**
     * 完成重试
     */
    void completeRetry(SysNoticeMsg message, Date time);

}
