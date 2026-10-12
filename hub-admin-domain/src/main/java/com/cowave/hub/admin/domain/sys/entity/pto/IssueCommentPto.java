package com.cowave.hub.admin.domain.sys.entity.pto;

import lombok.Getter;
import lombok.Setter;
import com.cowave.hub.admin.domain.sys.entity.SysIssueComment;
import com.cowave.hub.admin.domain.sys.enums.IssueReactionType;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class IssueCommentPto extends SysIssueComment {

    /**
     * 评论人或操作人名称
     */
    private String userName;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 被回复用户名称
     */
    private String replyUserName;

    /**
     * 本人评价
     */
    private IssueReactionType reactionType;

    /**
     * 是否允许编辑和删除
     */
    private boolean editable;
}
