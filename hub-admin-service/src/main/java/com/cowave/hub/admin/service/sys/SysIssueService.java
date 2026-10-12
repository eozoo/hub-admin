package com.cowave.hub.admin.service.sys;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.command.IssueCommentCreate;
import com.cowave.hub.admin.domain.sys.entity.command.IssueCommentUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.IssueCreate;
import com.cowave.hub.admin.domain.sys.entity.command.RatingSubmit;
import com.cowave.hub.admin.domain.sys.entity.pto.RatingPto;
import com.cowave.hub.admin.domain.sys.entity.command.IssueReactionUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.IssueStatusUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.IssueUpdate;
import com.cowave.hub.admin.domain.sys.entity.pto.IssuePto;
import com.cowave.hub.admin.domain.sys.entity.pto.IssueCommentPto;
import com.cowave.hub.admin.domain.sys.entity.query.IssueQuery;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysIssueService {

    /**
     * 列表
     */
    Page<IssuePto> list(IssueQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    IssuePto info(Long id);

    /**
     * 新增
     */
    void add(IssueCreate issueCreate);

    /**
     * 修改
     */
    void edit(IssueUpdate issueUpdate);

    /**
     * 删除
     */
    void delete(Long id);

    /**
     * 修改状态
     */
    void updateStatus(IssueStatusUpdate statusUpdate);

    /**
     * 评论列表
     */
    List<IssueCommentPto> commentList(Long issueId);

    /**
     * 新增评论
     */
    void commentAdd(IssueCommentCreate commentCreate);

    /**
     * 修改评论
     */
    void commentEdit(IssueCommentUpdate commentUpdate);

    /**
     * 删除评论
     */
    void commentDelete(Long id);

    /**
     * 评价
     */
    void react(IssueReactionUpdate reactionUpdate);

    /**
     * 评分统计
     */
    RatingPto rating();

    /**
     * 评分
     */
    void rate(RatingSubmit ratingSubmit);

}
