package com.cowave.hub.admin.infra.sys.dao;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.sys.entity.SysIssueRating;
import com.cowave.hub.admin.domain.sys.entity.pto.RatingPto;
import com.cowave.hub.admin.infra.sys.mapper.SysIssueRatingMapper;
import com.cowave.hub.admin.domain.sys.entity.SysIssue;
import com.cowave.hub.admin.domain.sys.entity.SysIssueComment;
import com.cowave.hub.admin.domain.sys.entity.SysIssueReaction;
import com.cowave.hub.admin.domain.sys.entity.pto.IssueCommentPto;
import com.cowave.hub.admin.domain.sys.entity.pto.IssuePto;
import com.cowave.hub.admin.domain.sys.entity.query.IssueQuery;
import com.cowave.hub.admin.domain.sys.enums.IssueCommentType;
import com.cowave.hub.admin.domain.sys.enums.IssueReactionTarget;
import com.cowave.hub.admin.domain.sys.enums.IssueStatus;
import com.cowave.hub.admin.domain.sys.repository.SysIssueRepository;
import com.cowave.hub.admin.infra.sys.mapper.SysIssueCommentMapper;
import com.cowave.hub.admin.infra.sys.mapper.SysIssueMapper;
import com.cowave.hub.admin.infra.sys.mapper.SysIssueReactionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class SysIssueDao extends ServiceImpl<SysIssueMapper, SysIssue> implements SysIssueRepository {
    private final SysIssueCommentMapper commentMapper;
    private final SysIssueReactionMapper reactionMapper;
    private final SysIssueRatingMapper ratingMapper;


    @Override
    public Page<IssuePto> queryList(IssueQuery query, Integer userId, long pageIndex, long pageSize) {
        return baseMapper.queryList(new Page<>(pageIndex, pageSize), query, userId);
    }

    @Override
    public IssuePto queryInfo(Long id, Integer userId) {
        return baseMapper.queryInfo(id, userId);
    }

    @Override
    public List<IssueCommentPto> queryCommentList(Long issueId, Integer userId) {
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
    public RatingPto queryRating(Integer userId) {
        return ratingMapper.queryRating(userId);
    }

    @Override
    public boolean edit(SysIssue issue) {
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
    public boolean editComment(SysIssueComment comment) {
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
        if (reaction.getReactionType() == null) {
            return reactionMapper.delete(new LambdaQueryWrapper<SysIssueReaction>()
                    .eq(SysIssueReaction::getReactionId, preReaction.getReactionId())
                    .eq(SysIssueReaction::getReactionType, preReaction.getReactionType())) > 0;
        }
        return reactionMapper.update(null, new LambdaUpdateWrapper<SysIssueReaction>()
                .eq(SysIssueReaction::getReactionId, preReaction.getReactionId())
                .eq(SysIssueReaction::getReactionType, preReaction.getReactionType())
                .set(SysIssueReaction::getReactionType, reaction.getReactionType())
                .set(SysIssueReaction::getUpdateBy, reaction.getUpdateBy())
                .set(SysIssueReaction::getUpdateTime, reaction.getUpdateTime())) > 0;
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
