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
package com.cowave.hub.admin.domain.sys.biz.impl;

import com.cowave.hub.admin.domain.sys.entity.SysIssueRating;
import com.cowave.hub.admin.domain.sys.biz.IssueBiz;
import com.cowave.hub.admin.domain.sys.entity.SysIssue;
import com.cowave.hub.admin.domain.sys.entity.SysIssueComment;
import com.cowave.hub.admin.domain.sys.entity.SysIssueReaction;
import com.cowave.hub.admin.domain.sys.enums.IssueCommentType;
import com.cowave.hub.admin.domain.sys.enums.IssueReactionTarget;
import com.cowave.hub.admin.domain.sys.enums.IssueReactionType;
import com.cowave.hub.admin.domain.sys.enums.IssueStatus;
import com.cowave.hub.admin.domain.sys.repository.IssueRepository;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.http.client.asserts.HttpHintException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;
import static com.cowave.zoo.http.client.constants.HttpCode.FORBIDDEN;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class IssueBizImpl implements IssueBiz {
    private final IssueRepository issueRepository;

    @Override
    public void add(SysIssue issue) {
        issueRepository.save(issue);
    }

    @Override
    public boolean update(SysIssue issue, Integer userId, boolean operator) {
        HttpAsserts.isTrue(operator || Objects.equals(userId, issue.getUserId()), FORBIDDEN, "{admin.issue.edit.denied}");
        return issueRepository.update(issue);
    }

    @Override
    public void delete(SysIssue issue, Integer userId, boolean operator) {
        HttpAsserts.isTrue(operator || Objects.equals(userId, issue.getUserId()), FORBIDDEN, "{admin.issue.edit.denied}");
        issueRepository.delete(issue);
    }

    @Override
    public void updateStatus(SysIssue issue, IssueStatus status, String remark, Integer userId) {
        IssueStatus beforeStatus = issue.getStatus();
        if (beforeStatus == status) {
            return;
        }
        // 按原状态写入；并发请求已经达到同一目标时，不再追加重复轨迹。
        issue.setStatus(status);
        issue.setStatusUser(userId);
        issue.setStatusTime(issue.getUpdateTime());
        boolean changed = issueRepository.updateStatus(issue, beforeStatus);
        if (!changed) {
            SysIssue preIssue = issueRepository.queryById(issue.getIssueId());
            if (preIssue == null || preIssue.getStatus() == status) {
                return;
            }
            throw new HttpHintException(BAD_REQUEST, "{admin.issue.changed}");
        }
        // 状态及轨迹属于同一事务，关闭或解决不关闭评论、回复和评价。
        SysIssueComment event = new SysIssueComment();
        event.setIssueId(issue.getIssueId());
        event.setCommentType(IssueCommentType.STATUS_CHANGE);
        event.setUserId(userId);
        event.setContent(remark);
        event.setBeforeStatus(beforeStatus);
        event.setAfterStatus(status);
        event.setCreateBy(issue.getUpdateBy());
        event.setCreateTime(issue.getUpdateTime());
        issueRepository.saveComment(event);
    }

    @Override
    public void commentAdd(SysIssueComment comment, Long parentId) {
        // 更新聚合计数同时确认问题仍可见，删除与新增并发时整体回滚。
        boolean active = issueRepository.updateCounts(comment.getIssueId(), 1, 0, 0);
        HttpAsserts.isTrue(active, BAD_REQUEST, "{admin.issue.not.exist}");
        if (parentId != null) {
            SysIssueComment parent = issueRepository.queryCommentById(parentId);
            HttpAsserts.isTrue(parent != null && parent.getCommentType() == IssueCommentType.COMMENT
                    && Objects.equals(parent.getIssueId(), comment.getIssueId()),
                    BAD_REQUEST, "{admin.issue.comment.parent.invalid}");
            comment.setParentId(parentId);
            comment.setRootId(parent.getRootId() == 0 ? parentId : parent.getRootId());
            comment.setReplyUserId(parent.getUserId());
        }
        issueRepository.saveComment(comment);
    }

    @Override
    public boolean commentUpdate(SysIssueComment comment, Integer userId, boolean operator) {
        HttpAsserts.equals(IssueCommentType.COMMENT, comment.getCommentType(), BAD_REQUEST, "{admin.issue.comment.event}");
        HttpAsserts.isTrue(operator || Objects.equals(userId, comment.getUserId()), FORBIDDEN, "{admin.issue.edit.denied}");
        boolean active = issueRepository.updateCounts(comment.getIssueId(), 0, 0, 0);
        if (!active) {
            return false;
        }
        return issueRepository.updateComment(comment);
    }

    @Override
    public void commentDelete(SysIssueComment comment, Integer userId, boolean operator) {
        HttpAsserts.equals(IssueCommentType.COMMENT, comment.getCommentType(), BAD_REQUEST, "{admin.issue.comment.event}");
        HttpAsserts.isTrue(operator || Objects.equals(userId, comment.getUserId()), FORBIDDEN, "{admin.issue.edit.denied}");
        // 按聚合、评论的顺序写入，避免与评价计数形成相反的加锁顺序。
        boolean active = issueRepository.updateCounts(comment.getIssueId(), 0, 0, 0);
        if (!active) {
            return;
        }
        // 删除只影响当前评论，保留原记录占位和其他用户的回复。
        boolean deleted = issueRepository.deleteComment(comment);
        if (deleted) {
            issueRepository.updateCounts(comment.getIssueId(), -1, 0, 0);
        }
    }

    @Override
    public void react(SysIssueReaction reaction) {
        SysIssueReaction preReaction = issueRepository.queryReaction(
                reaction.getTargetType(), reaction.getTargetId(), reaction.getUserId());
        IssueReactionType beforeType = preReaction == null ? null : preReaction.getReactionType();
        IssueReactionType afterType = reaction.getReactionType();
        if (beforeType == afterType) {
            return;
        }
        // 唯一键和原评价条件保证只有一次变更生效，重复点击不抛并发异常。
        boolean changed;
        if (preReaction == null) {
            changed = issueRepository.saveReaction(reaction);
        } else if (afterType == null) {
            changed = issueRepository.removeReaction(preReaction);
        } else {
            changed = issueRepository.updateReaction(preReaction, reaction);
        }
        if (!changed) {
            return;
        }
        int likes = (afterType == IssueReactionType.LIKE ? 1 : 0) - (beforeType == IssueReactionType.LIKE ? 1 : 0);
        int dislikes = (afterType == IssueReactionType.DISLIKE ? 1 : 0) - (beforeType == IssueReactionType.DISLIKE ? 1 : 0);
        boolean active;
        if (reaction.getTargetType() == IssueReactionTarget.ISSUE) {
            active = issueRepository.updateCounts(reaction.getIssueId(), 0, likes, dislikes);
        } else {
            // 先确认聚合仍可见，再更新评论计数，避免给已删除内容留下新评价。
            active = issueRepository.updateCounts(reaction.getIssueId(), 0, 0, 0);
            if (active) {
                active = issueRepository.updateCommentCounts(reaction.getTargetId(), likes, dislikes);
            }
        }
        HttpAsserts.isTrue(active, BAD_REQUEST, "{admin.issue.not.exist}");
    }
    @Override
    public void rate(SysIssueRating rating) {
        issueRepository.rate(rating);
    }

}
