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
package com.cowave.hub.admin.infra.sys.dao;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.sys.entity.SysIssueRating;
import com.cowave.hub.admin.domain.sys.entity.dto.RatingDto;
import com.cowave.hub.admin.infra.sys.mapper.IssueRatingMapper;
import com.cowave.hub.admin.domain.sys.entity.SysIssue;
import com.cowave.hub.admin.domain.sys.entity.SysIssueComment;
import com.cowave.hub.admin.domain.sys.entity.SysIssueReaction;
import com.cowave.hub.admin.domain.sys.entity.dto.IssueCommentDto;
import com.cowave.hub.admin.domain.sys.entity.dto.IssueDto;
import com.cowave.hub.admin.domain.sys.entity.query.IssueQuery;
import com.cowave.hub.admin.domain.sys.enums.IssueCommentType;
import com.cowave.hub.admin.domain.sys.enums.IssueReactionTarget;
import com.cowave.hub.admin.domain.sys.enums.IssueStatus;
import com.cowave.hub.admin.domain.sys.repository.IssueRepository;
import com.cowave.hub.admin.infra.sys.mapper.IssueCommentMapper;
import com.cowave.hub.admin.infra.sys.mapper.IssueMapper;
import com.cowave.hub.admin.infra.sys.mapper.IssueReactionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class IssueDao extends ServiceImpl<IssueMapper, SysIssue> implements IssueRepository {
    private final IssueCommentMapper commentMapper;
    private final IssueReactionMapper reactionMapper;
    private final IssueRatingMapper ratingMapper;


    @Override
    public Page<IssueDto> queryList(IssueQuery query, Integer userId, long pageIndex, long pageSize) {
        return baseMapper.queryList(new Page<>(pageIndex, pageSize), query, userId);
    }

    @Override
    public IssueDto queryInfo(Long id, Integer userId) {
        return baseMapper.queryInfo(id, userId);
    }

    @Override
    public List<IssueCommentDto> queryCommentList(Long issueId, Integer userId) {
        return commentMapper.queryCommentList(issueId, userId);
    }

    @Override
    public SysIssue queryById(Long id) {
        return lambdaQuery().eq(SysIssue::getIssueId, id).eq(SysIssue::getIsDeleted, 0).one();
    }

    @Override
    public SysIssueComment queryCommentById(Long id) {
        return commentMapper.selectOne(new LambdaQueryWrapper<SysIssueComment>()
                .eq(SysIssueComment::getCommentId, id).eq(SysIssueComment::getIsDeleted, 0));
    }

    @Override
    public SysIssueReaction queryReaction(IssueReactionTarget targetType, Long targetId, Integer userId) {
        return reactionMapper.selectOne(new LambdaQueryWrapper<SysIssueReaction>()
                .eq(SysIssueReaction::getTargetType, targetType).eq(SysIssueReaction::getTargetId, targetId)
                .eq(SysIssueReaction::getUserId, userId));
    }

    @Override
    public RatingDto queryRating(Integer userId) {
        return ratingMapper.queryRating(userId);
    }

    @Override
    public boolean update(SysIssue issue) {
        return lambdaUpdate().eq(SysIssue::getIssueId, issue.getIssueId()).eq(SysIssue::getIsDeleted, 0)
                .set(SysIssue::getTitle, issue.getTitle()).set(SysIssue::getContent, issue.getContent())
                .set(SysIssue::getIssueType, issue.getIssueType())
                .set(SysIssue::getUpdateBy, issue.getUpdateBy()).set(SysIssue::getUpdateTime, issue.getUpdateTime()).update();
    }

    @Override
    public boolean delete(SysIssue issue) {
        return lambdaUpdate().eq(SysIssue::getIssueId, issue.getIssueId()).eq(SysIssue::getIsDeleted, 0)
                .set(SysIssue::getIsDeleted, 1).set(SysIssue::getUpdateBy, issue.getUpdateBy())
                .set(SysIssue::getUpdateTime, issue.getUpdateTime()).update();
    }

    @Override
    public boolean updateStatus(SysIssue issue, IssueStatus beforeStatus) {
        return lambdaUpdate().eq(SysIssue::getIssueId, issue.getIssueId()).eq(SysIssue::getIsDeleted, 0)
                .eq(SysIssue::getStatus, beforeStatus).set(SysIssue::getStatus, issue.getStatus())
                .set(SysIssue::getStatusUser, issue.getStatusUser()).set(SysIssue::getStatusTime, issue.getStatusTime())
                .set(SysIssue::getUpdateBy, issue.getUpdateBy()).set(SysIssue::getUpdateTime, issue.getUpdateTime()).update();
    }

    @Override
    public void saveComment(SysIssueComment comment) {
        commentMapper.insert(comment);
    }

    @Override
    public boolean updateComment(SysIssueComment comment) {
        return commentMapper.update(null, new LambdaUpdateWrapper<SysIssueComment>()
                .eq(SysIssueComment::getCommentId, comment.getCommentId()).eq(SysIssueComment::getIsDeleted, 0)
                .eq(SysIssueComment::getCommentType, IssueCommentType.COMMENT)
                .set(SysIssueComment::getContent, comment.getContent()).set(SysIssueComment::getUpdateBy, comment.getUpdateBy())
                .set(SysIssueComment::getUpdateTime, comment.getUpdateTime())) > 0;
    }

    @Override
    public boolean deleteComment(SysIssueComment comment) {
        return commentMapper.update(null, new LambdaUpdateWrapper<SysIssueComment>()
                .eq(SysIssueComment::getCommentId, comment.getCommentId()).eq(SysIssueComment::getIsDeleted, 0)
                .eq(SysIssueComment::getCommentType, IssueCommentType.COMMENT)
                .set(SysIssueComment::getIsDeleted, 1).set(SysIssueComment::getContent, "")
                .set(SysIssueComment::getUpdateBy, comment.getUpdateBy())
                .set(SysIssueComment::getUpdateTime, comment.getUpdateTime())) > 0;
    }

    @Override
    public boolean saveReaction(SysIssueReaction reaction) {
        return reactionMapper.insertReaction(reaction) > 0;
    }

    @Override
    public boolean updateReaction(SysIssueReaction preReaction, SysIssueReaction reaction) {
        return reactionMapper.update(null, new LambdaUpdateWrapper<SysIssueReaction>()
                .eq(SysIssueReaction::getReactionId, preReaction.getReactionId())
                .eq(SysIssueReaction::getReactionType, preReaction.getReactionType())
                .set(SysIssueReaction::getReactionType, reaction.getReactionType())
                .set(SysIssueReaction::getUpdateBy, reaction.getUpdateBy())
                .set(SysIssueReaction::getUpdateTime, reaction.getUpdateTime())) > 0;
    }

    @Override
    public boolean removeReaction(SysIssueReaction preReaction) {
        return reactionMapper.delete(new LambdaQueryWrapper<SysIssueReaction>()
                .eq(SysIssueReaction::getReactionId, preReaction.getReactionId())
                .eq(SysIssueReaction::getReactionType, preReaction.getReactionType())) > 0;
    }

    @Override
    public boolean updateCounts(Long issueId, int comments, int likes, int dislikes) {
        return baseMapper.updateCounts(issueId, comments, likes, dislikes) > 0;
    }

    @Override
    public boolean updateCommentCounts(Long commentId, int likes, int dislikes) {
        return commentMapper.updateCommentCounts(commentId, likes, dislikes) > 0;
    }
    @Override
    public int rate(SysIssueRating rating) {
        return ratingMapper.rate(rating);
    }

}
