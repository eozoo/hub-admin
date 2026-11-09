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
package com.cowave.hub.admin.infra.notice.dao;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.notice.entity.SysNotice;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeComment;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeMsg;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeReaction;
import com.cowave.hub.admin.domain.notice.entity.dto.NoticeMsgDto;
import com.cowave.hub.admin.domain.notice.entity.query.NoticeMsgQuery;
import com.cowave.hub.admin.domain.notice.entity.query.NoticeQuery;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.enums.NoticeCommentStatus;
import com.cowave.hub.admin.domain.notice.enums.NoticeReactionTarget;
import com.cowave.hub.admin.domain.notice.enums.NoticeReactionType;
import com.cowave.hub.admin.domain.notice.enums.NoticeReadStatus;
import com.cowave.hub.admin.domain.notice.enums.NoticeStatus;
import com.cowave.hub.admin.domain.notice.enums.NoticeRetryStatus;
import com.cowave.hub.admin.domain.notice.enums.NoticeSendStatus;
import com.cowave.hub.admin.domain.notice.repository.NoticeRepository;
import com.cowave.hub.admin.infra.notice.mapper.NoticeCommentMapper;
import com.cowave.hub.admin.infra.notice.mapper.NoticeMapper;
import com.cowave.hub.admin.infra.notice.mapper.NoticeMsgMapper;
import com.cowave.hub.admin.infra.notice.mapper.NoticeReactionMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class NoticeDao extends ServiceImpl<NoticeMapper, SysNotice> implements NoticeRepository {
    private final NoticeMsgMapper msgMapper;
    private final NoticeCommentMapper commentMapper;
    private final NoticeReactionMapper reactionMapper;

    @Override
    public Page<SysNotice> queryList(Integer tenantId, Integer senderId, NoticeQuery query,
                                     Long typeId, NoticeChannelType channelType, long pageIndex, long pageSize) {
        return lambdaQuery().eq(SysNotice::getTenantId, tenantId).eq(SysNotice::getIsDeleted, 0)
                .eq(typeId != null, SysNotice::getTypeId, typeId).eq(channelType != null, SysNotice::getChannelType, channelType)
                .eq(senderId != null, SysNotice::getSenderId, senderId)
                .like(StringUtils.isNotBlank(query.getKeyword()), SysNotice::getTitle, query.getKeyword())
                .eq(query.getNoticeStatus() != null, SysNotice::getNoticeStatus, query.getNoticeStatus())
                .eq(query.getNoticePriority() != null, SysNotice::getNoticePriority, query.getNoticePriority())
                .orderByDesc(SysNotice::getCreateTime, SysNotice::getNoticeId)
                .page(new Page<>(pageIndex, pageSize));
    }

    @Override
    public SysNotice queryById(Integer tenantId, Integer senderId, Long id, Long typeId, NoticeChannelType channelType) {
        return lambdaQuery().eq(SysNotice::getTenantId, tenantId).eq(SysNotice::getNoticeId, id)
                .eq(typeId != null, SysNotice::getTypeId, typeId).eq(channelType != null, SysNotice::getChannelType, channelType)
                .eq(SysNotice::getIsDeleted, 0).eq(senderId != null, SysNotice::getSenderId, senderId).one();
    }

    @Override
    public Page<SysNoticeMsg> queryReaders(Integer tenantId, Long noticeId, long pageIndex, long pageSize) {
        return msgMapper.selectPage(new Page<>(pageIndex, pageSize),
                new LambdaQueryWrapper<SysNoticeMsg>().eq(SysNoticeMsg::getTenantId, tenantId)
                        .eq(SysNoticeMsg::getNoticeId, noticeId)
                        .orderByAsc(SysNoticeMsg::getReadStatus, SysNoticeMsg::getMsgId));
    }

    @Override
    public Page<NoticeMsgDto> queryMsgList(List<Integer> tenantIds, Integer userId, NoticeMsgQuery query, long pageIndex, long pageSize) {
        return msgMapper.queryMsgList(new Page<>(pageIndex, pageSize), tenantIds, userId, query);
    }

    @Override
    public SysNotice queryVisibleById(Integer tenantId, Integer userId, boolean adminUser, Long noticeId, NoticeChannelType channelType) {
        return lambdaQuery().eq(SysNotice::getNoticeId, noticeId)
                .eq(SysNotice::getIsDeleted, 0).eq(SysNotice::getNoticeStatus, NoticeStatus.PUBLISHED)
                .eq(channelType != null, SysNotice::getChannelType, channelType)
                .and(scope -> scope.eq(SysNotice::getTenantId, tenantId)
                        .and(!adminUser, visible -> visible.eq(SysNotice::getSenderId, userId).or().exists(
                                "SELECT 1 FROM sys_notice_msg m WHERE m.tenant_id = sys_notice.tenant_id "
                                        + "AND m.notice_id = sys_notice.notice_id AND m.user_id = {0} "
                                        + "AND m.delete_status = 0", userId))
                        .or().eq(SysNotice::getTenantId, 1).exists(
                                "SELECT 1 FROM sys_notice_msg m WHERE m.tenant_id = sys_notice.tenant_id "
                                        + "AND m.notice_id = sys_notice.notice_id AND m.user_id = {0} "
                                        + "AND m.delete_status = 0", userId)).one();
    }

    @Override
    public long countUnread(List<Integer> tenantIds, Integer userId, NoticeChannelType channelType) {
        return msgMapper.countUnread(tenantIds, userId, channelType);
    }

    @Override
    public List<SysNoticeComment> queryCommentList(Integer tenantId, Long noticeId) {
        return commentMapper.selectList(new LambdaQueryWrapper<SysNoticeComment>()
                .eq(SysNoticeComment::getTenantId, tenantId).eq(SysNoticeComment::getNoticeId, noticeId)
                .eq(SysNoticeComment::getIsDeleted, 0).eq(SysNoticeComment::getStatus, NoticeCommentStatus.NORMAL)
                .orderByDesc(SysNoticeComment::getIsPinned, SysNoticeComment::getCreateTime, SysNoticeComment::getCommentId));
    }

    @Override
    public List<SysNoticeReaction> queryCommentReactions(Integer tenantId, Long noticeId, Integer userId) {
        return reactionMapper.selectList(new LambdaQueryWrapper<SysNoticeReaction>()
                .eq(SysNoticeReaction::getTenantId, tenantId).eq(SysNoticeReaction::getNoticeId, noticeId)
                .eq(SysNoticeReaction::getTargetType, NoticeReactionTarget.COMMENT)
                .eq(SysNoticeReaction::getUserId, userId));
    }

    @Override
    public SysNoticeComment queryComment(Integer tenantId, Long id) {
        return commentMapper.selectOne(new LambdaQueryWrapper<SysNoticeComment>()
                .eq(SysNoticeComment::getTenantId, tenantId).eq(SysNoticeComment::getCommentId, id)
                .eq(SysNoticeComment::getIsDeleted, 0).eq(SysNoticeComment::getStatus, NoticeCommentStatus.NORMAL));
    }

    @Override
    public SysNoticeComment queryCommentByTenants(List<Integer> tenantIds, Long id) {
        return commentMapper.selectOne(new LambdaQueryWrapper<SysNoticeComment>()
                .in(SysNoticeComment::getTenantId, tenantIds).eq(SysNoticeComment::getCommentId, id)
                .eq(SysNoticeComment::getIsDeleted, 0).eq(SysNoticeComment::getStatus, NoticeCommentStatus.NORMAL));
    }

    @Override
    public SysNoticeReaction queryReaction(Integer tenantId, NoticeReactionTarget targetType, Long targetId, Integer userId) {
        return reactionMapper.selectOne(new LambdaQueryWrapper<SysNoticeReaction>()
                .eq(SysNoticeReaction::getTenantId, tenantId).eq(SysNoticeReaction::getTargetType, targetType)
                .eq(SysNoticeReaction::getTargetId, targetId).eq(SysNoticeReaction::getUserId, userId));
    }

    @Override
    public Long queryCommentNoticeId(Integer tenantId, Long id) {
        SysNoticeComment comment = commentMapper.selectOne(new LambdaQueryWrapper<SysNoticeComment>()
                .select(SysNoticeComment::getNoticeId)
                .eq(SysNoticeComment::getTenantId, tenantId).eq(SysNoticeComment::getCommentId, id));
        return comment == null ? null : comment.getNoticeId();
    }

    @Override
    public List<SysNoticeReaction> queryLikeList(Integer tenantId, NoticeReactionTarget targetType, Long targetId) {
        return reactionMapper.selectList(new LambdaQueryWrapper<SysNoticeReaction>()
                .eq(SysNoticeReaction::getTenantId, tenantId).eq(SysNoticeReaction::getTargetType, targetType)
                .eq(SysNoticeReaction::getTargetId, targetId).eq(SysNoticeReaction::getReactionType, NoticeReactionType.LIKE)
                .orderByDesc(SysNoticeReaction::getUpdateTime));
    }

    @Override
    public SysNoticeMsg queryMsgById(Integer tenantId, Long id) {
        return msgMapper.selectOne(new LambdaQueryWrapper<SysNoticeMsg>()
                .eq(SysNoticeMsg::getTenantId, tenantId).eq(SysNoticeMsg::getMsgId, id));
    }

    @Override
    public SysNoticeMsg queryUserMsgById(List<Integer> tenantIds, Integer userId, Long id) {
        return msgMapper.selectOne(new LambdaQueryWrapper<SysNoticeMsg>()
                .in(SysNoticeMsg::getTenantId, tenantIds).eq(SysNoticeMsg::getUserId, userId)
                .eq(SysNoticeMsg::getMsgId, id));
    }

    @Override
    public boolean updateDraft(SysNotice notice) {
        return lambdaUpdate().eq(SysNotice::getTenantId, notice.getTenantId())
                .eq(SysNotice::getNoticeId, notice.getNoticeId()).eq(SysNotice::getIsDeleted, 0)
                .eq(notice.getTypeId() != null, SysNotice::getTypeId, notice.getTypeId())
                .eq(notice.getChannelType() != null, SysNotice::getChannelType, notice.getChannelType())
                .eq(SysNotice::getNoticeStatus, NoticeStatus.DRAFT)
                .set(SysNotice::getTitle, notice.getTitle()).set(SysNotice::getContent, notice.getContent())
                .set(SysNotice::getNoticePriority, notice.getNoticePriority())
                .set(SysNotice::getTargetScope, notice.getTargetScope(),
                        "typeHandler=com.cowave.zoo.framework.support.mybatis.handler.JsonObjectHandler")
                .set(SysNotice::getUpdateBy, notice.getUpdateBy()).set(SysNotice::getUpdateTime, notice.getUpdateTime())
                .update();
    }

    @Override
    public boolean updateStatus(SysNotice notice, NoticeStatus preStatus) {
        return lambdaUpdate().eq(SysNotice::getTenantId, notice.getTenantId())
                .eq(SysNotice::getNoticeId, notice.getNoticeId()).eq(SysNotice::getIsDeleted, 0)
                .eq(notice.getTypeId() != null, SysNotice::getTypeId, notice.getTypeId())
                .eq(notice.getChannelType() != null, SysNotice::getChannelType, notice.getChannelType())
                .eq(SysNotice::getNoticeStatus, preStatus)
                .set(SysNotice::getNoticeStatus, notice.getNoticeStatus())
                .set(SysNotice::getIsDeleted, notice.getIsDeleted())
                .set(SysNotice::getReceiverCount, notice.getReceiverCount())
                .set(SysNotice::getPublishTime, notice.getPublishTime())
                .set(SysNotice::getRevokeTime, notice.getRevokeTime())
                .set(SysNotice::getUpdateBy, notice.getUpdateBy()).set(SysNotice::getUpdateTime, notice.getUpdateTime())
                .update();
    }

    @Override
    public boolean publish(SysNotice notice, Date preUpdateTime) {
        return lambdaUpdate().eq(SysNotice::getTenantId, notice.getTenantId())
                .eq(SysNotice::getNoticeId, notice.getNoticeId()).eq(SysNotice::getIsDeleted, 0)
                .eq(notice.getTypeId() != null, SysNotice::getTypeId, notice.getTypeId())
                .eq(notice.getChannelType() != null, SysNotice::getChannelType, notice.getChannelType())
                .eq(SysNotice::getNoticeStatus, NoticeStatus.DRAFT)
                .eq(SysNotice::getUpdateTime, preUpdateTime)
                .set(SysNotice::getNoticeStatus, NoticeStatus.PUBLISHING)
                .set(SysNotice::getUpdateBy, notice.getUpdateBy()).set(SysNotice::getUpdateTime, notice.getUpdateTime())
                .update();
    }

    @Override
    public void saveMsgs(List<SysNoticeMsg> receivers) {
        for (int offset = 0; offset < receivers.size(); offset += 500) {
            msgMapper.insertMsgs(receivers.subList(offset, Math.min(offset + 500, receivers.size())));
        }
    }

    @Override
    public void updateInteraction(SysNotice notice) {
        lambdaUpdate().eq(SysNotice::getTenantId, notice.getTenantId())
                .eq(SysNotice::getNoticeId, notice.getNoticeId()).eq(SysNotice::getIsDeleted, 0)
                .eq(notice.getTypeId() != null, SysNotice::getTypeId, notice.getTypeId())
                .eq(notice.getChannelType() != null, SysNotice::getChannelType, notice.getChannelType())
                .set(SysNotice::getCommentEnabled, notice.getCommentEnabled())
                .set(SysNotice::getUpdateBy, notice.getUpdateBy()).set(SysNotice::getUpdateTime, notice.getUpdateTime())
                .update();
    }

    @Override
    public boolean readMsg(Integer tenantId, Integer userId, Long noticeId, Date time, NoticeChannelType channelType) {
        return msgMapper.update(null, new LambdaUpdateWrapper<SysNoticeMsg>()
                .eq(SysNoticeMsg::getTenantId, tenantId).eq(SysNoticeMsg::getUserId, userId)
                .exists(channelType != null, "SELECT 1 FROM sys_notice n WHERE n.tenant_id = sys_notice_msg.tenant_id "
                        + "AND n.notice_id = sys_notice_msg.notice_id AND n.channel_type = {0}", channelType == null ? null : channelType.getVal())
                .eq(SysNoticeMsg::getNoticeId, noticeId).eq(SysNoticeMsg::getDeleteStatus, 0)
                .eq(SysNoticeMsg::getReadStatus, NoticeReadStatus.UNREAD)
                .set(SysNoticeMsg::getReadStatus, NoticeReadStatus.READ).set(SysNoticeMsg::getReadTime, time)
                .set(SysNoticeMsg::getUpdateTime, time)) == 1;
    }

    @Override
    public void deleteMsg(Integer tenantId, Integer userId, Long msgId, Date time, NoticeChannelType channelType) {
        msgMapper.update(null, new LambdaUpdateWrapper<SysNoticeMsg>()
                .eq(SysNoticeMsg::getTenantId, tenantId).eq(SysNoticeMsg::getUserId, userId)
                .exists(channelType != null, "SELECT 1 FROM sys_notice n WHERE n.tenant_id = sys_notice_msg.tenant_id "
                        + "AND n.notice_id = sys_notice_msg.notice_id AND n.channel_type = {0}", channelType == null ? null : channelType.getVal())
                .eq(SysNoticeMsg::getMsgId, msgId).eq(SysNoticeMsg::getDeleteStatus, 0)
                .set(SysNoticeMsg::getDeleteStatus, 1).set(SysNoticeMsg::getDeleteTime, time)
                .set(SysNoticeMsg::getUpdateTime, time));
    }

    @Override
    public void saveComment(SysNoticeComment comment) {
        commentMapper.insert(comment);
    }

    @Override
    public boolean deleteComment(SysNoticeComment comment) {
        return commentMapper.update(null, new LambdaUpdateWrapper<SysNoticeComment>()
                .eq(SysNoticeComment::getTenantId, comment.getTenantId())
                .eq(SysNoticeComment::getCommentId, comment.getCommentId()).eq(SysNoticeComment::getIsDeleted, 0)
                .set(SysNoticeComment::getIsDeleted, 1).set(SysNoticeComment::getUpdateBy, comment.getUpdateBy())
                .set(SysNoticeComment::getUpdateTime, comment.getUpdateTime())) == 1;
    }

    @Override
    public void pinComment(SysNoticeComment comment) {
        commentMapper.update(null, new LambdaUpdateWrapper<SysNoticeComment>()
                .eq(SysNoticeComment::getTenantId, comment.getTenantId())
                .eq(SysNoticeComment::getNoticeId, comment.getNoticeId())
                .eq(SysNoticeComment::getCommentId, comment.getCommentId())
                .eq(SysNoticeComment::getIsDeleted, 0).eq(SysNoticeComment::getStatus, NoticeCommentStatus.NORMAL)
                .set(SysNoticeComment::getIsPinned, comment.getIsPinned())
                .set(SysNoticeComment::getUpdateBy, comment.getUpdateBy())
                .set(SysNoticeComment::getUpdateTime, comment.getUpdateTime()));
    }

    @Override
    public void updateCounts(Integer tenantId, Long noticeId, int readCount, int commentCount, int likeCount, int dislikeCount) {
        lambdaUpdate().eq(SysNotice::getTenantId, tenantId).eq(SysNotice::getNoticeId, noticeId)
                .setSql("read_count = GREATEST(0, read_count + {0}), comment_count = GREATEST(0, comment_count + {1}), "
                        + "like_count = GREATEST(0, like_count + {2}), dislike_count = GREATEST(0, dislike_count + {3})",
                        readCount, commentCount, likeCount, dislikeCount).update();
    }

    @Override
    public void updateCommentCounts(Integer tenantId, Long commentId, int likeCount, int dislikeCount) {
        commentMapper.update(null, new LambdaUpdateWrapper<SysNoticeComment>()
                .eq(SysNoticeComment::getTenantId, tenantId).eq(SysNoticeComment::getCommentId, commentId)
                .setSql("like_count = GREATEST(0, like_count + {0}), dislike_count = GREATEST(0, dislike_count + {1})",
                        likeCount, dislikeCount));
    }

    @Override
    public boolean saveReaction(SysNoticeReaction reaction) {
        return reactionMapper.insertReaction(reaction) == 1;
    }

    @Override
    public boolean updateReaction(SysNoticeReaction preReaction, NoticeReactionType reactionType, Date time) {
        LambdaQueryWrapper<SysNoticeReaction> query = new LambdaQueryWrapper<SysNoticeReaction>()
                .eq(SysNoticeReaction::getTenantId, preReaction.getTenantId())
                .eq(SysNoticeReaction::getReactionId, preReaction.getReactionId())
                .eq(SysNoticeReaction::getReactionType, preReaction.getReactionType());
        SysNoticeReaction reaction = new SysNoticeReaction();
        reaction.setReactionType(reactionType);
        reaction.setUpdateTime(time);
        return reactionMapper.update(reaction, query) == 1;
    }
    @Override
    public boolean removeReaction(SysNoticeReaction preReaction) {
        return reactionMapper.delete(new LambdaQueryWrapper<SysNoticeReaction>()
                .eq(SysNoticeReaction::getTenantId, preReaction.getTenantId())
                .eq(SysNoticeReaction::getReactionId, preReaction.getReactionId())
                .eq(SysNoticeReaction::getReactionType, preReaction.getReactionType())) == 1;
    }

    @Override
    public void saveMsg(SysNoticeMsg message) {
        msgMapper.insert(message);
    }

    @Override
    public boolean beginRetry(SysNoticeMsg message, int preRetryCount) {
        return msgMapper.update(null, new LambdaUpdateWrapper<SysNoticeMsg>()
                .eq(SysNoticeMsg::getTenantId, message.getTenantId()).eq(SysNoticeMsg::getMsgId, message.getMsgId())
                .eq(SysNoticeMsg::getStatus, NoticeSendStatus.FAILURE).eq(SysNoticeMsg::getDeleteStatus, 0)
                .ne(SysNoticeMsg::getRetryStatus, NoticeRetryStatus.RETRYING)
                .eq(SysNoticeMsg::getRetryCount, preRetryCount)
                .set(SysNoticeMsg::getRetryStatus, message.getRetryStatus())
                .set(SysNoticeMsg::getRetryCount, message.getRetryCount())
                .set(SysNoticeMsg::getMaxRetries, message.getMaxRetries())
                .set(SysNoticeMsg::getRetryInterval, message.getRetryInterval())
                .set(SysNoticeMsg::getRetryPolicy, message.getRetryPolicy())
                .set(SysNoticeMsg::getNextRetryTime, null)
                .set(SysNoticeMsg::getLastAttemptTime, message.getLastAttemptTime())
                .set(SysNoticeMsg::getUpdateTime, message.getUpdateTime())) == 1;
    }

    @Override
    public boolean completeRetry(SysNoticeMsg message) {
        return msgMapper.update(null, new LambdaUpdateWrapper<SysNoticeMsg>()
                .eq(SysNoticeMsg::getTenantId, message.getTenantId()).eq(SysNoticeMsg::getMsgId, message.getMsgId())
                .eq(SysNoticeMsg::getRetryStatus, NoticeRetryStatus.RETRYING)
                .eq(SysNoticeMsg::getRetryCount, message.getRetryCount())
                .set(SysNoticeMsg::getRecipient, message.getRecipient())
                .set(SysNoticeMsg::getRecipientType, message.getRecipientType())
                .set(SysNoticeMsg::getStatus, message.getStatus())
                .set(SysNoticeMsg::getRetryStatus, message.getRetryStatus())
                .set(SysNoticeMsg::getNextRetryTime, message.getNextRetryTime())
                .set(SysNoticeMsg::getErrorCode, message.getErrorCode())
                .set(SysNoticeMsg::getErrorMessage, message.getErrorMessage())
                .set(SysNoticeMsg::getUpdateTime, message.getUpdateTime())) == 1;
    }

    @Override
    public boolean queryVisible(Integer tenantId, Integer userId, boolean adminUser,
                                Long noticeId, Long managedTypeId, NoticeChannelType channelType) {
        return baseMapper.queryVisible(tenantId, userId, adminUser, noticeId, managedTypeId, channelType);
    }


    @Override
    public boolean saveByEventId(SysNotice notice) {
        return baseMapper.saveByEventId(notice) == 1;
    }
}
