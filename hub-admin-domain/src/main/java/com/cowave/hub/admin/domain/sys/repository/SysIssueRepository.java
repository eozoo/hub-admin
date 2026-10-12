package com.cowave.hub.admin.domain.sys.repository;

import com.cowave.hub.admin.domain.sys.entity.SysIssueRating;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.sys.repository.facade.SysIssueRepositoryFacade;
import com.cowave.hub.admin.domain.sys.entity.SysIssue;
import com.cowave.hub.admin.domain.sys.entity.SysIssueComment;
import com.cowave.hub.admin.domain.sys.entity.SysIssueReaction;
import com.cowave.hub.admin.domain.sys.enums.IssueStatus;

/**
 * @author shanhuiming
 */
public interface SysIssueRepository extends SysIssueRepositoryFacade, IService<SysIssue> {

    /**
     * 修改
     */
    boolean edit(SysIssue issue);

    /**
     * 删除
     */
    boolean delete(SysIssue issue);

    /**
     * 修改状态
     */
    boolean updateStatus(SysIssue issue, IssueStatus beforeStatus);

    /**
     * 新增评论
     */
    void saveComment(SysIssueComment comment);

    /**
     * 修改评论
     */
    boolean editComment(SysIssueComment comment);

    /**
     * 删除评论
     */
    boolean deleteComment(SysIssueComment comment);

    /**
     * 新增评价
     */
    boolean saveReaction(SysIssueReaction reaction);

    /**
     * 修改或取消评价
     */
    boolean updateReaction(SysIssueReaction preReaction, SysIssueReaction reaction);

    /**
     * 更新问题统计
     */
    boolean updateCounts(Long issueId, int comments, int likes, int dislikes);

    /**
     * 更新评论评价统计
     */
    boolean updateCommentCounts(Long commentId, int likes, int dislikes);

    /**
     * 评分
     */
    int rate(SysIssueRating rating);

}
