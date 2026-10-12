package com.cowave.hub.admin.domain.sys.biz;

import com.cowave.hub.admin.domain.sys.entity.SysIssueRating;
import com.cowave.hub.admin.domain.sys.entity.SysIssue;
import com.cowave.hub.admin.domain.sys.entity.SysIssueComment;
import com.cowave.hub.admin.domain.sys.entity.SysIssueReaction;
import com.cowave.hub.admin.domain.sys.enums.IssueStatus;

/**
 * @author shanhuiming
 */
public interface SysIssueBiz {

    /**
     * 新增
     */
    void add(SysIssue issue);

    /**
     * 修改
     */
    boolean edit(SysIssue issue, Integer userId, boolean operator);

    /**
     * 删除
     */
    void delete(SysIssue issue, Integer userId, boolean operator);

    /**
     * 修改状态
     */
    void updateStatus(SysIssue issue, IssueStatus status, String remark, Integer userId);

    /**
     * 新增评论
     */
    void commentAdd(SysIssueComment comment, Long parentId);

    /**
     * 修改评论
     */
    boolean commentEdit(SysIssueComment comment, Integer userId, boolean operator);

    /**
     * 删除评论
     */
    void commentDelete(SysIssueComment comment, Integer userId, boolean operator);

    /**
     * 评价
     */
    void react(SysIssueReaction reaction);

    /**
     * 评分
     */
    void rate(SysIssueRating rating);

}
