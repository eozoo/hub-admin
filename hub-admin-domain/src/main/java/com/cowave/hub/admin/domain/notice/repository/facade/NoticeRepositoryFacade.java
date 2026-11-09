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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.notice.entity.SysNotice;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeComment;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeMsg;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeReaction;
import com.cowave.hub.admin.domain.notice.entity.dto.NoticeMsgDto;
import com.cowave.hub.admin.domain.notice.entity.query.NoticeMsgQuery;
import com.cowave.hub.admin.domain.notice.entity.query.NoticeQuery;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.enums.NoticeReactionTarget;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface NoticeRepositoryFacade {

    /**
     * 列表
     */
    Page<SysNotice> queryList(Integer tenantId, Integer senderId, NoticeQuery query,
                              Long typeId, NoticeChannelType channelType, long pageIndex, long pageSize);

    /**
     * 详情
     */
    SysNotice queryById(Integer tenantId, Integer senderId, Long id, Long typeId, NoticeChannelType channelType);

    /**
     * 已读情况
     */
    Page<SysNoticeMsg> queryReaders(Integer tenantId, Long noticeId, long pageIndex, long pageSize);

    /**
     * 消息列表
     */
    Page<NoticeMsgDto> queryMsgList(List<Integer> tenantIds, Integer userId, NoticeMsgQuery query, long pageIndex, long pageSize);

    /**
     * 消息详情
     */
    SysNotice queryVisibleById(Integer tenantId, Integer userId, boolean adminUser, Long noticeId, NoticeChannelType channelType);

    /**
     * 未读消息计数
     */
    long countUnread(List<Integer> tenantIds, Integer userId, NoticeChannelType channelType);

    /**
     * 评论列表
     */
    List<SysNoticeComment> queryCommentList(Integer tenantId, Long noticeId);

    /**
     * 用户评论评价
     */
    List<SysNoticeReaction> queryCommentReactions(Integer tenantId, Long noticeId, Integer userId);

    /**
     * 评论详情
     */
    SysNoticeComment queryComment(Integer tenantId, Long id);

    /**
     * 按租户范围查询评论
     */
    SysNoticeComment queryCommentByTenants(List<Integer> tenantIds, Long id);

    /**
     * 当前评价
     */
    SysNoticeReaction queryReaction(Integer tenantId, NoticeReactionTarget targetType, Long targetId, Integer userId);

    /**
     * 查询评论所属消息
     */
    Long queryCommentNoticeId(Integer tenantId, Long id);

    /**
     * 点赞人列表
     */
    List<SysNoticeReaction> queryLikeList(Integer tenantId, NoticeReactionTarget targetType, Long targetId);

    /**
     * 消息接收记录
     */
    SysNoticeMsg queryMsgById(Integer tenantId, Long id);

    /**
     * 用户的消息接收记录
     */
    SysNoticeMsg queryUserMsgById(List<Integer> tenantIds, Integer userId, Long id);

    /**
     * 消息是否可见
     */
    boolean queryVisible(Integer tenantId, Integer userId, boolean adminUser, Long noticeId,
                         Long managedTypeId, NoticeChannelType channelType);

}
