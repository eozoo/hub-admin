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
package com.cowave.hub.admin.service.notice.impl;

import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.enums.NoticeStatus;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.notice.biz.NoticeBiz;
import com.cowave.hub.admin.domain.notice.entity.SysNotice;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeMsg;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeComment;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeReaction;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeCommentCreate;
import com.cowave.hub.admin.domain.notice.entity.dto.NoticeMsgDto;
import com.cowave.hub.admin.domain.notice.entity.query.NoticeMsgQuery;
import com.cowave.hub.admin.domain.notice.entity.vo.NoticeCommentVo;
import com.cowave.hub.admin.domain.notice.entity.vo.NoticeMsgVo;
import com.cowave.hub.admin.domain.notice.enums.NoticeReactionTarget;
import com.cowave.hub.admin.domain.notice.enums.NoticeLikeStatus;
import com.cowave.hub.admin.domain.notice.enums.NoticeReactionType;
import com.cowave.hub.admin.domain.notice.repository.facade.NoticeRepositoryFacade;
import com.cowave.hub.admin.service.notice.support.HtmlContentSupport;
import com.cowave.hub.admin.domain.notice.enums.NoticeContentFormat;
import com.cowave.hub.admin.domain.sys.enums.OpModule;
import com.cowave.hub.admin.domain.sys.entity.dto.AttachDto;
import com.cowave.hub.admin.domain.sys.repository.facade.AttachRepositoryFacade;
import com.cowave.hub.admin.service.notice.NoticeMsgService;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;


/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class NoticeMsgServiceImpl implements NoticeMsgService {
    private final NoticeRepositoryFacade noticeRepositoryFacade;
    private final HtmlContentSupport htmlContentSupport;
    private final AttachRepositoryFacade attachRepositoryFacade;
    private final NoticeBiz noticeBiz;

    @Override
    public Page<NoticeMsgDto> msgList(NoticeMsgQuery query, long pageIndex, long pageSize) {
        query.setChannelType(NoticeChannelType.SYSTEM);
        query.setNoticeStatus(NoticeStatus.PUBLISHED);
        query.setNoticeDeleted(0);
        query.setDeleteStatus(0);
        return noticeRepositoryFacade.queryMsgList(List.of(Access.tenantId(), 1), Access.userId(), query, pageIndex, pageSize);
    }

    @Override
    public NoticeMsgVo info(Long noticeId) {
        SysNotice notice = noticeRepositoryFacade.queryVisibleById(Access.tenantId(),
                Access.userId(), Access.isAdminUser(), noticeId, NoticeChannelType.SYSTEM);
        if (notice == null) {
            return null;
        }
        NoticeMsgVo vo = NoticeMsgVo.fromNotice(notice);
        if (notice.getContentFormat() == NoticeContentFormat.RICH_TEXT
                && notice.getContent() != null && notice.getContent().contains("data-owner-id")) {
            List<AttachDto> attachments = attachRepositoryFacade.queryByOwner(
                    String.valueOf(noticeId), OpModule.SYSTEM_NOTICE, null);
            Map<String, String> keys = Collections.copyToMap(attachments,
                    attach -> String.valueOf(attach.getId()), AttachDto::getAccessKey);
            vo.setContent(htmlContentSupport.fillAccessKeys(notice.getContent(), keys));
        }
        SysNoticeReaction reaction = noticeRepositoryFacade.queryReaction(notice.getTenantId(),
                NoticeReactionTarget.NOTICE, noticeId, Access.userId());
        vo.setReactionType(reaction == null ? null : reaction.getReactionType());
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void msgRead(Long noticeId) {
        SysNotice notice = noticeRepositoryFacade.queryVisibleById(Access.tenantId(),
                Access.userId(), Access.isAdminUser(), noticeId, NoticeChannelType.SYSTEM);
        if (notice != null) {
            noticeBiz.msgRead(notice.getTenantId(), Access.userId(), noticeId, Access.accessTime(), NoticeChannelType.SYSTEM);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void msgDelete(Long msgId) {
        SysNoticeMsg msg = noticeRepositoryFacade.queryUserMsgById(List.of(Access.tenantId(), 1), Access.userId(), msgId);
        if (msg != null) {
            noticeBiz.msgDelete(msg.getTenantId(), Access.userId(), msgId, Access.accessTime(), NoticeChannelType.SYSTEM);
        }
    }

    @Override
    public long msgUnReadCount() {
        return noticeRepositoryFacade.countUnread(List.of(Access.tenantId(), 1), Access.userId(), NoticeChannelType.SYSTEM);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void msgLike(Long noticeId, NoticeLikeStatus likeStatus) {
        SysNotice notice = noticeRepositoryFacade.queryVisibleById(Access.tenantId(),
                Access.userId(), Access.isAdminUser(), noticeId, NoticeChannelType.SYSTEM);
        if (notice == null) {
            return;
        }
        SysNoticeReaction preReaction = noticeRepositoryFacade.queryReaction(
                notice.getTenantId(), NoticeReactionTarget.NOTICE, noticeId, Access.userId());
        SysNoticeReaction reaction = new SysNoticeReaction();
        reaction.setTargetType(NoticeReactionTarget.NOTICE);
        reaction.setTargetId(noticeId);
        reaction.setUserId(Access.userId());
        reaction.setUserName(Access.userName());
        reaction.setReactionType(likeStatus.toReactionType());
        reaction.setCreateTime(Access.accessTime());
        reaction.setUpdateTime(reaction.getCreateTime());
        noticeBiz.react(notice, preReaction, reaction);
    }

    @Override
    public List<NoticeCommentVo> commentList(Long noticeId) {
        SysNotice notice = noticeRepositoryFacade.queryVisibleById(Access.tenantId(),
                Access.userId(), Access.isAdminUser(), noticeId, NoticeChannelType.SYSTEM);
        if (notice == null) {
            return List.of();
        }
        List<SysNoticeComment> comments = noticeRepositoryFacade.queryCommentList(notice.getTenantId(), noticeId);
        List<SysNoticeReaction> reactions = noticeRepositoryFacade.queryCommentReactions(notice.getTenantId(), noticeId, Access.userId());
        Map<Long, NoticeReactionType> reactionTypes = Collections.copyToMap(
                reactions, SysNoticeReaction::getTargetId, SysNoticeReaction::getReactionType);
        return Collections.copyToList(comments,
                comment -> NoticeCommentVo.fromComment(comment, Access.userId(), reactionTypes.get(comment.getCommentId())));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void commentAdd(NoticeCommentCreate commentCreate) {
        SysNotice notice = noticeRepositoryFacade.queryVisibleById(Access.tenantId(),
                Access.userId(), Access.isAdminUser(), commentCreate.getNoticeId(), NoticeChannelType.SYSTEM);
        if (notice == null) {
            return;
        }
        SysNoticeComment comment = commentCreate.newComment();
        comment.setTenantId(notice.getTenantId());
        comment.setCommentUserId(Access.userId());
        comment.setCommentUserName(Access.userName());
        noticeBiz.commentAdd(notice, comment, commentCreate.getParentId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void commentDelete(Long commentId) {
        SysNoticeComment comment = noticeRepositoryFacade.queryCommentByTenants(List.of(Access.tenantId(), 1), commentId);
        if (comment == null) {
            return;
        }
        SysNotice notice = noticeRepositoryFacade.queryVisibleById(Access.tenantId(),
                Access.userId(), Access.isAdminUser(), comment.getNoticeId(), NoticeChannelType.SYSTEM);
        if (notice == null) {
            return;
        }
        comment.setUpdateBy(Access.userAccount());
        comment.setUpdateTime(Access.accessTime());
        noticeBiz.commentDelete(notice, comment, Access.userId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void commentPin(Long commentId, boolean pinned) {
        SysNoticeComment comment = noticeRepositoryFacade.queryCommentByTenants(List.of(Access.tenantId(), 1), commentId);
        if (comment == null) {
            return;
        }
        SysNotice notice = noticeRepositoryFacade.queryVisibleById(Access.tenantId(),
                Access.userId(), Access.isAdminUser(), comment.getNoticeId(), NoticeChannelType.SYSTEM);
        if (notice == null) {
            return;
        }
        comment.setIsPinned(pinned ? 1 : 0);
        comment.setUpdateBy(Access.userAccount());
        comment.setUpdateTime(Access.accessTime());
        noticeBiz.commentPin(notice, comment, Access.userId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void commentLike(Long commentId, NoticeLikeStatus likeStatus) {
        SysNoticeComment comment = noticeRepositoryFacade.queryCommentByTenants(List.of(Access.tenantId(), 1), commentId);
        if (comment == null) {
            return;
        }
        SysNotice notice = noticeRepositoryFacade.queryVisibleById(Access.tenantId(),
                Access.userId(), Access.isAdminUser(), comment.getNoticeId(), NoticeChannelType.SYSTEM);
        if (notice == null) {
            return;
        }
        SysNoticeReaction preReaction = noticeRepositoryFacade.queryReaction(
                notice.getTenantId(), NoticeReactionTarget.COMMENT, commentId, Access.userId());
        SysNoticeReaction reaction = new SysNoticeReaction();
        reaction.setTargetType(NoticeReactionTarget.COMMENT);
        reaction.setTargetId(commentId);
        reaction.setUserId(Access.userId());
        reaction.setUserName(Access.userName());
        reaction.setReactionType(likeStatus.toReactionType());
        reaction.setCreateTime(Access.accessTime());
        reaction.setUpdateTime(reaction.getCreateTime());
        noticeBiz.react(notice, preReaction, reaction);
    }

    @Override
    public List<SysNoticeReaction> likeList(NoticeReactionTarget targetType, Long targetId) {
        Long noticeId = targetId;
        if (targetType == NoticeReactionTarget.COMMENT) {
            SysNoticeComment comment = noticeRepositoryFacade.queryCommentByTenants(List.of(Access.tenantId(), 1), targetId);
            if (comment == null) {
                return List.of();
            }
            noticeId = comment.getNoticeId();
        }
        SysNotice notice = noticeRepositoryFacade.queryVisibleById(Access.tenantId(),
                Access.userId(), Access.isAdminUser(), noticeId, NoticeChannelType.SYSTEM);
        if (notice == null) {
            return List.of();
        }
        return noticeRepositoryFacade.queryLikeList(notice.getTenantId(), targetType, targetId);
    }
}
