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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeReaction;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeCommentCreate;
import com.cowave.hub.admin.domain.notice.entity.dto.NoticeMsgDto;
import com.cowave.hub.admin.domain.notice.entity.query.NoticeMsgQuery;
import com.cowave.hub.admin.domain.notice.entity.vo.NoticeCommentVo;
import com.cowave.hub.admin.domain.notice.entity.vo.NoticeMsgVo;
import com.cowave.hub.admin.domain.notice.enums.NoticeReactionTarget;
import com.cowave.hub.admin.domain.notice.enums.NoticeLikeStatus;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface NoticeMsgService {

    /**
     * 消息列表
     */
    Page<NoticeMsgDto> msgList(NoticeMsgQuery query, long pageIndex, long pageSize);

    /**
     * 消息详情
     */
    NoticeMsgVo info(Long noticeId);

    /**
     * 阅读消息
     */
    void msgRead(Long noticeId);

    /**
     * 删除消息
     */
    void msgDelete(Long msgId);

    /**
     * 未读消息计数
     */
    long msgUnReadCount();

    /**
     * 消息好评差评
     */
    void msgLike(Long noticeId, NoticeLikeStatus likeStatus);

    /**
     * 评论列表
     */
    List<NoticeCommentVo> commentList(Long noticeId);

    /**
     * 新增评论
     */
    void commentAdd(NoticeCommentCreate commentCreate);

    /**
     * 删除评论
     */
    void commentDelete(Long commentId);

    /**
     * 评论置顶
     */
    void commentPin(Long commentId, boolean pinned);

    /**
     * 评论好评差评
     */
    void commentLike(Long commentId, NoticeLikeStatus likeStatus);

    /**
     * 点赞人列表
     */
    List<SysNoticeReaction> likeList(NoticeReactionTarget targetType, Long targetId);
}
