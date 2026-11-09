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
package com.cowave.hub.admin.domain.notice.repository;

import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.notice.entity.SysNotice;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeComment;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeMsg;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeReaction;
import com.cowave.hub.admin.domain.notice.enums.NoticeReactionType;
import com.cowave.hub.admin.domain.notice.enums.NoticeStatus;
import com.cowave.hub.admin.domain.notice.repository.facade.NoticeRepositoryFacade;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface NoticeRepository extends NoticeRepositoryFacade, IService<SysNotice> {

    /**
     * 修改草稿
     */
    boolean updateDraft(SysNotice notice);

    /**
     * 更新状态
     */
    boolean updateStatus(SysNotice notice, NoticeStatus preStatus);

    /**
     * 发布
     */
    boolean publish(SysNotice notice, Date preUpdateTime);

    /**
     * 保存接收人
     */
    void saveMsgs(List<SysNoticeMsg> receivers);

    /**
     * 互动开关
     */
    void updateInteraction(SysNotice notice);

    /**
     * 阅读消息
     */
    boolean readMsg(Integer tenantId, Integer userId, Long noticeId, Date time, NoticeChannelType channelType);

    /**
     * 删除消息
     */
    void deleteMsg(Integer tenantId, Integer userId, Long msgId, Date time, NoticeChannelType channelType);

    /**
     * 新增评论
     */
    void saveComment(SysNoticeComment comment);

    /**
     * 删除评论
     */
    boolean deleteComment(SysNoticeComment comment);

    /**
     * 评论置顶
     */
    void pinComment(SysNoticeComment comment);

    /**
     * 更新统计
     */
    void updateCounts(Integer tenantId, Long noticeId, int readCount, int commentCount, int likeCount, int dislikeCount);

    /**
     * 更新评论评价统计
     */
    void updateCommentCounts(Integer tenantId, Long commentId, int likeCount, int dislikeCount);

    /**
     * 新增评价
     */
    boolean saveReaction(SysNoticeReaction reaction);

    /**
     * 修改评价
     */
    boolean updateReaction(SysNoticeReaction preReaction, NoticeReactionType reactionType, Date time);

    /**
     * 取消评价
     */
    boolean removeReaction(SysNoticeReaction preReaction);

    /**
     * 保存消息接收记录
     */
    void saveMsg(SysNoticeMsg message);

    /**
     * 开始重试
     */
    boolean beginRetry(SysNoticeMsg message, int preRetryCount);

    /**
     * 完成重试
     */
    boolean completeRetry(SysNoticeMsg message);


    /**
     * 按事件标识保存消息
     */
    boolean saveByEventId(SysNotice notice);
}
