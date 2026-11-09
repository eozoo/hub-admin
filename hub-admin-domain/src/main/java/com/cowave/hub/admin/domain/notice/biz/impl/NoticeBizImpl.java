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
package com.cowave.hub.admin.domain.notice.biz.impl;

import com.cowave.hub.admin.domain.notice.biz.NoticeBiz;
import com.cowave.hub.admin.domain.notice.entity.SysNotice;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTypeChannel;
import com.cowave.hub.admin.domain.notice.enums.NoticeRetryPolicy;
import com.cowave.hub.admin.domain.notice.enums.NoticeRetryStatus;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeComment;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeMsg;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeReaction;
import com.cowave.hub.admin.domain.notice.entity.bo.NoticeTargetScope;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.enums.NoticeReactionTarget;
import com.cowave.hub.admin.domain.notice.enums.NoticeReactionType;
import com.cowave.hub.admin.domain.notice.enums.NoticeReadStatus;
import com.cowave.hub.admin.domain.notice.enums.NoticeRecordMode;
import com.cowave.hub.admin.domain.notice.enums.NoticeSendStatus;
import com.cowave.hub.admin.domain.notice.enums.NoticeStatus;
import com.cowave.hub.admin.domain.notice.repository.NoticeRepository;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserNameDto;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac.repository.UserRepository;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;
import static com.cowave.zoo.http.client.constants.HttpCode.FORBIDDEN;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class NoticeBizImpl implements NoticeBiz {
    private final NoticeRepository noticeRepository;
    private final UserRepository userRepository;

    @Override
    public void add(SysNotice notice) {
        noticeRepository.save(notice);
    }

    @Override
    public void delete(SysNotice notice) {
        NoticeStatus preStatus = notice.getNoticeStatus();
        HttpAsserts.isFalse(preStatus == NoticeStatus.PUBLISHING,
                BAD_REQUEST, "{admin.notice.status.invalid}");
        // 已发布的改为撤销
        if (preStatus == NoticeStatus.PUBLISHED) {
            notice.setNoticeStatus(NoticeStatus.REVOKED);
            notice.setRevokeTime(notice.getUpdateTime());
        } else {
            // 标记删除
            notice.setIsDeleted(1);
        }
        boolean updated = noticeRepository.updateStatus(notice, preStatus);
        HttpAsserts.isTrue(updated, BAD_REQUEST, "{admin.notice.changed}");
    }

    @Override
    public void update(SysNotice notice) {
        HttpAsserts.equals(NoticeStatus.DRAFT, notice.getNoticeStatus(),
                BAD_REQUEST, "{admin.notice.edit.unpublish}");
        boolean updated = noticeRepository.updateDraft(notice);
        HttpAsserts.isTrue(updated, BAD_REQUEST, "{admin.notice.changed}");
    }

    @Override
    public List<UserNameDto> publish(SysNotice notice, String publishUser, Date publishTime) {
        if (notice.getNoticeStatus() == NoticeStatus.PUBLISHED) {
            return List.of();
        }
        HttpAsserts.notBlank(notice.getContent(), BAD_REQUEST, "{admin.notice.content.null}");
        HttpAsserts.equals(NoticeStatus.DRAFT, notice.getNoticeStatus(),
                BAD_REQUEST, "{admin.notice.status.invalid}");

        // 展开发送范围为实际接收人，发布后保留当时的接收人快照。
        NoticeTargetScope scope = notice.getTargetScope();
        HttpAsserts.isFalse(scope.isEmpty(), BAD_REQUEST, "{admin.notice.targets.null}");
        List<UserNameDto> users = userRepository.queryRecipients(notice.getTenantId(),
                scope.isAll(), scope.getUserIds(), scope.getDeptIds(), scope.getRoleIds());
        HttpAsserts.notEmpty(users, BAD_REQUEST, "{admin.notice.receivers.empty}");

        // 增加中间状态PUBLISHING，避免并发编辑或发布
        Date preUpdateTime = notice.getUpdateTime();
        notice.setUpdateBy(publishUser);
        notice.setUpdateTime(publishTime);
        notice.setNoticeStatus(NoticeStatus.PUBLISHING);
        boolean claimed = noticeRepository.publish(notice, preUpdateTime);
        HttpAsserts.isTrue(claimed, BAD_REQUEST, "{admin.notice.changed}");

        // 消息记录
        List<SysNoticeMsg> msgList = new ArrayList<>();
        for (UserNameDto user : users) {
            SysNoticeMsg noticeMsg = new SysNoticeMsg();
            noticeMsg.setTenantId(notice.getTenantId());
            noticeMsg.setNoticeId(notice.getNoticeId());
            noticeMsg.setUserId(user.getUserId());
            noticeMsg.setUserName(user.getUserName());
            noticeMsg.setReadStatus(NoticeReadStatus.UNREAD);
            noticeMsg.setCreateTime(notice.getUpdateTime());
            noticeMsg.setUpdateTime(noticeMsg.getCreateTime());
            msgList.add(noticeMsg);
        }
        noticeRepository.saveMsgs(msgList);

        // 更新notice状态和统计信息
        notice.setReceiverCount(msgList.size());
        notice.setPublishTime(notice.getUpdateTime());
        notice.setNoticeStatus(NoticeStatus.PUBLISHED);
        boolean published = noticeRepository.updateStatus(notice, NoticeStatus.PUBLISHING);
        HttpAsserts.isTrue(published, BAD_REQUEST, "{admin.notice.changed}");
        return users;
    }

    @Override
    public void updateInteraction(SysNotice notice) {
        noticeRepository.updateInteraction(notice);
    }

    @Override
    public void msgRead(Integer tenantId, Integer userId, Long noticeId, Date time, NoticeChannelType channelType) {
        boolean read = noticeRepository.readMsg(tenantId, userId, noticeId, time, channelType);
        if (read) {
            noticeRepository.updateCounts(tenantId, noticeId, 1, 0, 0, 0);
        }
    }

    @Override
    public void msgDelete(Integer tenantId, Integer userId, Long msgId, Date time, NoticeChannelType channelType) {
        noticeRepository.deleteMsg(tenantId, userId, msgId, time, channelType);
    }

    @Override
    public void commentAdd(SysNotice notice, SysNoticeComment comment, Long parentId) {
        validInteraction(notice);
        if (parentId != null) {
            SysNoticeComment parent = noticeRepository.queryComment(notice.getTenantId(), parentId);
            HttpAsserts.isTrue(parent != null && parent.getNoticeId().equals(notice.getNoticeId()),
                    BAD_REQUEST, "{admin.notice.comment.parent.invalid}");
            comment.setParentId(parentId);
            comment.setRootId(parent.getRootId() == 0 ? parentId : parent.getRootId());
            comment.setLevel(parent.getLevel() + 1);
            comment.setReplyUserId(parent.getCommentUserId());
            comment.setReplyUserName(parent.getCommentUserName());
        }
        noticeRepository.saveComment(comment);
        noticeRepository.updateCounts(notice.getTenantId(),
                notice.getNoticeId(), 0, 1, 0, 0);
    }

    @Override
    public void commentDelete(SysNotice notice, SysNoticeComment comment, Integer userId) {
        // 关闭互动不影响已有评论的管理，删除仅限消息发布者与评论作者
        if (!Objects.equals(userId, notice.getSenderId()) && !Objects.equals(userId, comment.getCommentUserId())) {
            return;
        }
        boolean deleted = noticeRepository.deleteComment(comment);
        if (deleted) {
            noticeRepository.updateCounts(notice.getTenantId(),
                    notice.getNoticeId(), 0, -1, 0, 0);
        }
    }

    @Override
    public void commentPin(SysNotice notice, SysNoticeComment comment, Integer userId) {
        if (!Objects.equals(userId, notice.getSenderId())) {
            return;
        }
        noticeRepository.pinComment(comment);
    }

    @Override
    public void react(SysNotice notice, SysNoticeReaction preReaction, SysNoticeReaction reaction) {
        validInteraction(notice);
        // reactionType = null 表示取消
        NoticeReactionType reactionType = reaction.getReactionType();
        NoticeReactionType beforeType = preReaction == null ? null : preReaction.getReactionType();
        if (beforeType == reactionType) {
            return;
        }

        // 首次评价新增记录，后续评价按原状态变更或取消
        boolean changed;
        if (preReaction == null) {
            reaction.setTenantId(notice.getTenantId());
            reaction.setNoticeId(notice.getNoticeId());
            changed = noticeRepository.saveReaction(reaction);
        } else if (reactionType == null) {
            changed = noticeRepository.removeReaction(preReaction);
        } else {
            changed = noticeRepository.updateReaction(preReaction, reactionType, reaction.getUpdateTime());
        }
        if (!changed) {
            return;
        }

        int likes = 0;
        int dislikes = 0;
        // 先扣除原评价
        if (beforeType == NoticeReactionType.LIKE) {
            likes--;
        } else if (beforeType == NoticeReactionType.DISLIKE) {
            dislikes--;
        }
        // 计入新评价
        if (reactionType == NoticeReactionType.LIKE) {
            likes++;
        } else if (reactionType == NoticeReactionType.DISLIKE) {
            dislikes++;
        }
        // 更新统计
        if (reaction.getTargetType() == NoticeReactionTarget.NOTICE) {
            noticeRepository.updateCounts(notice.getTenantId(),
                    notice.getNoticeId(), 0, 0, likes, dislikes);
        } else {
            noticeRepository.updateCommentCounts(notice.getTenantId(), reaction.getTargetId(), likes, dislikes);
        }
    }

    @Override
    public boolean saveMessage(SysNotice notice, List<SysNoticeMsg> msgList) {
        List<SysNoticeMsg> list = new ArrayList<>();
        for (SysNoticeMsg msg : msgList) {
            // 非系统渠道时，根据策略进行保存
            if (notice.getChannelType() != NoticeChannelType.SYSTEM) {
                if (msg.getRecordMode() == NoticeRecordMode.NONE) {
                    continue;
                }
                if (msg.getRecordMode() == NoticeRecordMode.FAILURE && msg.getStatus() == NoticeSendStatus.SUCCESS) {
                    continue;
                }
            }
            list.add(msg);
        }
        // 如果没有消息记录需要保存，则不保留孤立的内容快照
        if (list.isEmpty()) {
            return false;
        }
        // 保存内容快照，和消息记录
        notice.setReceiverCount(msgList.size());
        boolean saved = notice.getEventId() == null ? noticeRepository.save(notice) : noticeRepository.saveByEventId(notice);
        if (!saved) {
            return false;
        }
        for (SysNoticeMsg message : list) {
            message.setNoticeId(notice.getNoticeId());
            message.setTenantId(notice.getTenantId());
            noticeRepository.saveMsg(message);
        }
        return true;
    }

    @Override
    public boolean beginRetry(SysNoticeMsg noticeMsg, SysNoticeTypeChannel policy, Date time) {
        if (noticeMsg.getStatus() != NoticeSendStatus.FAILURE
                || noticeMsg.getRetryStatus() == NoticeRetryStatus.RETRYING
                || policy == null || !policy.getRetryEnabled() || noticeMsg.getRetryCount() >= policy.getMaxRetries()) {
            return false;
        }
        // 重试采用最新策略
        int preRetryCount = noticeMsg.getRetryCount();
        noticeMsg.setRetryCount(preRetryCount + 1);
        noticeMsg.setRetryStatus(NoticeRetryStatus.RETRYING);
        noticeMsg.setNextRetryTime(null);
        noticeMsg.setMaxRetries(policy.getMaxRetries());
        noticeMsg.setRetryInterval(policy.getRetryInterval());
        noticeMsg.setRetryPolicy(policy.getRetryPolicy());
        noticeMsg.setLastAttemptTime(time);
        noticeMsg.setUpdateTime(time);
        // 使用preRetryCount作为并发更新条件
        return noticeRepository.beginRetry(noticeMsg, preRetryCount);
    }

    @Override
    public void completeRetry(SysNoticeMsg noticeMsg, Date time) {
        // 成功或次数耗尽时，结束重试
        noticeMsg.setNextRetryTime(null);
        if (noticeMsg.getStatus() == NoticeSendStatus.SUCCESS) {
            noticeMsg.setRetryStatus(NoticeRetryStatus.SUCCESS);
        } else if (noticeMsg.getRetryCount() >= noticeMsg.getMaxRetries()) {
            noticeMsg.setRetryStatus(NoticeRetryStatus.ABANDONED);
        } else {
            noticeMsg.setRetryStatus(NoticeRetryStatus.PENDING);
            long delay = noticeMsg.getRetryInterval() * 1000L;
            if (noticeMsg.getRetryPolicy() == NoticeRetryPolicy.EXPONENTIAL) {
                delay *= 1L << noticeMsg.getRetryCount();
            }
            noticeMsg.setNextRetryTime(new Date(time.getTime() + delay));
        }
        // 完成重试
        noticeMsg.setUpdateTime(time);
        boolean completed = noticeRepository.completeRetry(noticeMsg);
        HttpAsserts.isTrue(completed, BAD_REQUEST, "{admin.notice.retry.conflict}");
    }

    private void validInteraction(SysNotice notice) {
        HttpAsserts.equals(NoticeChannelType.SYSTEM, notice.getChannelType(),
                FORBIDDEN, "{admin.notice.interaction.unavailable}");
        HttpAsserts.equals(NoticeStatus.PUBLISHED, notice.getNoticeStatus(),
                FORBIDDEN, "{admin.notice.interaction.unavailable}");
        HttpAsserts.equals(EnableStatus.ENABLE, notice.getCommentEnabled(),
                FORBIDDEN, "{admin.notice.interaction.disabled}");
    }
}
