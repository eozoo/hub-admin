package com.cowave.hub.admin.domain.sys.repository.facade;

import com.cowave.hub.admin.domain.sys.entity.pto.RatingPto;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysIssue;
import com.cowave.hub.admin.domain.sys.entity.SysIssueComment;
import com.cowave.hub.admin.domain.sys.entity.SysIssueReaction;
import com.cowave.hub.admin.domain.sys.entity.pto.IssueCommentPto;
import com.cowave.hub.admin.domain.sys.entity.pto.IssuePto;
import com.cowave.hub.admin.domain.sys.entity.query.IssueQuery;
import com.cowave.hub.admin.domain.sys.enums.IssueReactionTarget;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysIssueRepositoryFacade {

    /**
     * 列表
     */
    Page<IssuePto> queryList(IssueQuery query, Integer userId, long pageIndex, long pageSize);

    /**
     * 详情
     */
    IssuePto queryInfo(Long id, Integer userId);

    /**
     * 评论列表
     */
    List<IssueCommentPto> queryCommentList(Long issueId, Integer userId);

    /**
     * id查询
     */
    SysIssue queryById(Long id);

    /**
     * 评论查询
     */
    SysIssueComment queryCommentById(Long id);

    /**
     * 本人评价
     */
    SysIssueReaction queryReaction(IssueReactionTarget targetType, Long targetId, Integer userId);

    /**
     * 评分统计
     */
    RatingPto queryRating(Integer userId);

}
