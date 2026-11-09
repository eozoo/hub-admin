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
package com.cowave.hub.admin.service.sys.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.enums.AccountType;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac.repository.facade.TenantRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.repository.facade.UserRepositoryFacade;
import com.cowave.hub.admin.domain.sys.enums.OpModule;
import com.cowave.hub.admin.domain.sys.biz.IssueBiz;
import com.cowave.hub.admin.domain.sys.entity.SysIssueRating;
import com.cowave.hub.admin.domain.sys.entity.command.RatingSubmit;
import com.cowave.hub.admin.domain.sys.entity.dto.RatingDto;
import com.cowave.hub.admin.domain.sys.entity.SysIssue;
import com.cowave.hub.admin.domain.sys.entity.SysIssueComment;
import com.cowave.hub.admin.domain.sys.entity.SysIssueReaction;
import com.cowave.hub.admin.domain.sys.entity.command.IssueCommentCreate;
import com.cowave.hub.admin.domain.sys.entity.command.IssueCommentUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.IssueCreate;
import com.cowave.hub.admin.domain.sys.entity.command.IssueReactionUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.IssueStatusUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.IssueUpdate;
import com.cowave.hub.admin.domain.sys.entity.dto.AttachDto;
import com.cowave.hub.admin.domain.sys.entity.dto.IssueCommentDto;
import com.cowave.hub.admin.domain.sys.entity.dto.IssueDto;
import com.cowave.hub.admin.domain.sys.entity.query.IssueQuery;
import com.cowave.hub.admin.domain.sys.enums.IssueCommentType;
import com.cowave.hub.admin.domain.sys.enums.IssueReactionTarget;
import com.cowave.hub.admin.domain.sys.enums.IssueReactionType;
import com.cowave.hub.admin.domain.sys.enums.IssueStatus;
import com.cowave.hub.admin.domain.sys.repository.facade.AttachRepositoryFacade;
import com.cowave.hub.admin.domain.sys.repository.facade.IssueRepositoryFacade;
import com.cowave.hub.admin.service.sys.IssueService;
import com.cowave.hub.admin.service.notice.support.HtmlContentSupport;
import com.cowave.hub.admin.domain.sys.biz.AttachBiz;
import com.cowave.zoo.http.client.asserts.HttpHintException;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.tools.Collections;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;
import static com.cowave.zoo.http.client.constants.HttpCode.FORBIDDEN;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class IssueServiceImpl implements IssueService {
    private final IssueRepositoryFacade issueRepositoryFacade;
    private final IssueBiz issueBiz;
    private final UserRepositoryFacade userRepositoryFacade;
    private final TenantRepositoryFacade tenantRepositoryFacade;
    private final HtmlContentSupport htmlContentSupport;
    private final AttachBiz attachBiz;
    private final AttachRepositoryFacade attachRepositoryFacade;

    @Override
    public Page<IssueDto> list(IssueQuery query, long pageIndex, long pageSize) {
        Integer userId = Access.userId();
        Page<IssueDto> page = issueRepositoryFacade.queryList(query, userId, pageIndex, pageSize);
        boolean operator = isOperator(userId);
        for (IssueDto issue : page.getRecords()) {
            issue.setOperator(operator);
            issue.setEditable(operator || Objects.equals(userId, issue.getUserId()));
        }
        return page;
    }

    @Override
    public IssueDto info(Long id) {
        Integer userId = Access.userId();
        IssueDto issue = issueRepositoryFacade.queryInfo(id, userId);
        if (issue != null) {
            if (issue.getContent().contains("data-owner-id")) {
                issue.setContent(fillAccessKeys(issue.getContent(), attachRepositoryFacade.queryByOwner(
                        String.valueOf(id), OpModule.SYSTEM_ISSUE, null)));
            }
            boolean operator = isOperator(userId);
            issue.setOperator(operator);
            issue.setEditable(operator || Objects.equals(userId, issue.getUserId()));
        }
        return issue;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(IssueCreate issueCreate) {
        SysIssue issue = issueCreate.newIssue();
        issue.setContent(cleanContent(issue.getContent()));
        issue.setUserId(Access.userId());
        issue.setStatusUser(issue.getUserId());
        issue.setStatusTime(Access.accessTime());
        issueBiz.add(issue);
        syncAttachments(issue.getIssueId(), OpModule.SYSTEM_ISSUE, issue.getContent());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(IssueUpdate issueUpdate) {
        SysIssue issue = issueRepositoryFacade.queryById(issueUpdate.getIssueId());
        if (issue == null) {
            return;
        }
        issue.setTitle(issueUpdate.getTitle().trim());
        issue.setContent(cleanContent(issueUpdate.getContent()));
        issue.setIssueType(issueUpdate.getIssueType());
        issue.setUpdateBy(Access.userAccount());
        issue.setUpdateTime(Access.accessTime());
        boolean updated = issueBiz.update(issue, Access.userId(), isOperator(Access.userId()));
        if (updated) {
            syncAttachments(issue.getIssueId(), OpModule.SYSTEM_ISSUE, issue.getContent());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(Long id) {
        SysIssue issue = issueRepositoryFacade.queryById(id);
        if (issue == null) {
            return;
        }
        issue.setUpdateBy(Access.userAccount());
        issue.setUpdateTime(Access.accessTime());
        issueBiz.delete(issue, Access.userId(), isOperator(Access.userId()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateStatus(IssueStatusUpdate statusUpdate) {
        if (statusUpdate.getStatus() == IssueStatus.CLOSED) {
            HttpAsserts.notBlank(statusUpdate.getRemark(), BAD_REQUEST, "{admin.issue.close.remark.null}");
        }
        HttpAsserts.isTrue(isOperator(Access.userId()), FORBIDDEN, "{admin.issue.status.denied}");
        SysIssue issue = issueRepositoryFacade.queryById(statusUpdate.getIssueId());
        if (issue == null) {
            return;
        }
        issue.setUpdateBy(Access.userAccount());
        issue.setUpdateTime(Access.accessTime());
        issueBiz.updateStatus(issue, statusUpdate.getStatus(), statusUpdate.getRemark(), Access.userId());
    }

    @Override
    public List<IssueCommentDto> commentList(Long issueId) {
        // 查询评论与状态轨迹，同时带出当前用户的评价。
        Integer userId = Access.userId();
        List<IssueCommentDto> comments = issueRepositoryFacade.queryCommentList(issueId, userId);
        boolean operator = isOperator(userId);

        // 仅为包含附件引用的有效评论批量查询关联，状态轨迹和删除占位不参与
        List<String> ownerIds = Collections.filterCopyToList(comments, comment -> String.valueOf(comment.getCommentId()),
                comment -> comment.getIsDeleted() == 0 && comment.getCommentType() == IssueCommentType.COMMENT
                        && comment.getContent().contains("data-owner-id"));
        Map<String, List<AttachDto>> attachments = Collections.groupToMap(
                attachRepositoryFacade.queryByOwners(ownerIds, OpModule.SYSTEM_ISSUE_COMMENT, null), AttachDto::getOwnerId);

        // 回填附件访问标识；编辑、删除仅向评论作者和系统运营人员开放，状态轨迹不可操作
        for (IssueCommentDto comment : comments) {
            if (comment.getIsDeleted() == 0 && comment.getCommentType() == IssueCommentType.COMMENT
                    && comment.getContent().contains("data-owner-id")) {
                comment.setContent(fillAccessKeys(comment.getContent(),
                        attachments.getOrDefault(String.valueOf(comment.getCommentId()), List.of())));
            }
            comment.setEditable(comment.getIsDeleted() == 0 && comment.getCommentType() == IssueCommentType.COMMENT
                    && (operator || Objects.equals(userId, comment.getUserId())));
        }
        return comments;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void commentAdd(IssueCommentCreate commentCreate) {
        SysIssueComment comment = new SysIssueComment();
        comment.setIssueId(commentCreate.getIssueId());
        comment.setContent(cleanContent(commentCreate.getContent()));
        comment.setUserId(Access.userId());
        issueBiz.commentAdd(comment, commentCreate.getParentId());
        syncAttachments(comment.getCommentId(), OpModule.SYSTEM_ISSUE_COMMENT, comment.getContent());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void commentUpdate(IssueCommentUpdate commentUpdate) {
        SysIssueComment comment = issueRepositoryFacade.queryCommentById(commentUpdate.getCommentId());
        if (comment == null || issueRepositoryFacade.queryById(comment.getIssueId()) == null) {
            return;
        }
        comment.setContent(cleanContent(commentUpdate.getContent()));
        comment.setUpdateBy(Access.userAccount());
        comment.setUpdateTime(Access.accessTime());
        boolean updated = issueBiz.commentUpdate(comment, Access.userId(), isOperator(Access.userId()));
        if (updated) {
            syncAttachments(comment.getCommentId(), OpModule.SYSTEM_ISSUE_COMMENT, comment.getContent());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void commentDelete(Long id) {
        SysIssueComment comment = issueRepositoryFacade.queryCommentById(id);
        if (comment == null || issueRepositoryFacade.queryById(comment.getIssueId()) == null) {
            return;
        }
        comment.setUpdateBy(Access.userAccount());
        comment.setUpdateTime(Access.accessTime());
        issueBiz.commentDelete(comment, Access.userId(), isOperator(Access.userId()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void react(IssueReactionUpdate reactionUpdate) {
        if (reactionUpdate.getTargetType() == IssueReactionTarget.ISSUE) {
            HttpAsserts.equals(reactionUpdate.getIssueId(), reactionUpdate.getTargetId(), BAD_REQUEST, "{admin.issue.reaction.target.invalid}");
        }
        SysIssue issue = issueRepositoryFacade.queryById(reactionUpdate.getIssueId());
        if (issue == null) {
            return;
        }
        if (reactionUpdate.getTargetType() == IssueReactionTarget.COMMENT) {
            SysIssueComment comment = issueRepositoryFacade.queryCommentById(reactionUpdate.getTargetId());
            HttpAsserts.isTrue(comment != null && comment.getCommentType() == IssueCommentType.COMMENT
                    && Objects.equals(comment.getIssueId(), issue.getIssueId()), BAD_REQUEST, "{admin.issue.reaction.target.invalid}");
        }
        SysIssueReaction reaction = new SysIssueReaction();
        reaction.setIssueId(issue.getIssueId());
        reaction.setTargetType(reactionUpdate.getTargetType());
        reaction.setTargetId(reactionUpdate.getTargetId());
        reaction.setUserId(Access.userId());
        reaction.setReactionType(reactionUpdate.getReactionType() == IssueReactionType.CANCEL ? null : reactionUpdate.getReactionType());
        // 自定义插入SQL使用相同时间和操作人，取消不持久化为评价值。
        reaction.setCreateBy(Access.userAccount());
        reaction.setCreateTime(Access.accessTime());
        reaction.setUpdateBy(reaction.getCreateBy());
        reaction.setUpdateTime(reaction.getCreateTime());
        issueBiz.react(reaction);
    }

    @Override
    public RatingDto rating() {
        return issueRepositoryFacade.queryRating(Access.userId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void rate(RatingSubmit ratingSubmit) {
        SysIssueRating rating = new SysIssueRating();
        rating.setUserId(Access.userId());
        rating.setScore(ratingSubmit.getScore());
        // 冲突更新只修改当前分数与更新信息，保留首次评分审计。
        rating.setCreateBy(Access.userAccount());
        rating.setCreateTime(Access.accessTime());
        rating.setUpdateBy(rating.getCreateBy());
        rating.setUpdateTime(rating.getCreateTime());
        issueBiz.rate(rating);
    }

    private String cleanContent(String content) {
        String html = htmlContentSupport.cleanRichText(content);
        HttpAsserts.isTrue(htmlContentSupport.hasContent(html), BAD_REQUEST, "{admin.issue.content.null}");
        return html;
    }

    private String fillAccessKeys(String content, List<AttachDto> attachments) {
        Map<String, String> keys = Collections.copyToMap(attachments,
                attach -> String.valueOf(attach.getId()), AttachDto::getAccessKey);
        return htmlContentSupport.fillAccessKeys(content, keys);
    }

    private void syncAttachments(Long id, String module, String content) {
        // 仅接受正文真实引用的关联ID，不依赖额外传入的附件集合
        Set<Long> ids;
        try {
            ids = htmlContentSupport.extractOwnerIds(content);
        } catch (IllegalArgumentException exception) {
            throw new HttpHintException(BAD_REQUEST, "{admin.attach.owner.invalid}");
        }
        String ownerId = String.valueOf(id);
        List<AttachDto> preAttachments = attachRepositoryFacade.queryByOwner(ownerId, module, null);
        Map<Long, AttachDto> retained = new HashMap<>();
        for (AttachDto attach : preAttachments) {
            retained.put(attach.getId(), attach);
        }
        List<Long> newIds = new ArrayList<>();
        for (Long attachId : ids) {
            if (!retained.containsKey(attachId)) {
                newIds.add(attachId);
            }
        }
        // 原宿主附件允许跨租户保留；新上传附件仍从当前租户查询，并由绑定规则校验上传人
        List<AttachDto> uploads = attachRepositoryFacade.queryByIds(Access.tenantId(), newIds);
        HttpAsserts.equals(newIds.size(), uploads.size(), BAD_REQUEST, "{admin.attach.owner.invalid}");
        for (AttachDto attach : uploads) {
            attachBiz.bindOwner(attach.getId(), ownerId, module, attach.getAttachType(), Access.userAccount(), Access.accessTime());
        }
        // 按原关联所属租户清理，切换租户后编辑也能正确清除已移除的媒体
        Map<Integer, List<Long>> removed = new HashMap<>();
        for (AttachDto attach : preAttachments) {
            if (!ids.contains(attach.getId())) {
                removed.computeIfAbsent(attach.getTenantId(), key -> new ArrayList<>()).add(attach.getId());
            }
        }
        for (Map.Entry<Integer, List<Long>> entry : removed.entrySet()) {
            attachBiz.removeOwners(entry.getKey(), ownerId, module, entry.getValue());
        }
    }

    // 系统租户运营账号
    private boolean isOperator(Integer userId) {
        SysUser user = userRepositoryFacade.queryAccountById(userId);
        return user != null && user.getUserType() == AccountType.OPERATIONS
                && user.getUserStatus() == EnableStatus.ENABLE
                && tenantRepositoryFacade.queryTenantAccess(userId, 1) != null;
    }
}
