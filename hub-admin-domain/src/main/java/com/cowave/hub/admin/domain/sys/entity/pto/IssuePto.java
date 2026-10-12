package com.cowave.hub.admin.domain.sys.entity.pto;

import lombok.Getter;
import lombok.Setter;
import com.cowave.hub.admin.domain.sys.entity.SysIssue;
import com.cowave.hub.admin.domain.sys.enums.IssueReactionType;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class IssuePto extends SysIssue {

    /**
     * 提交人名称
     */
    private String userName;

    /**
     * 提交人头像
     */
    private String userAvatar;

    /**
     * 本人评价
     */
    private IssueReactionType reactionType;

    /**
     * 是否具有运营权限
     */
    private boolean operator;

    /**
     * 是否允许编辑和删除
     */
    private boolean editable;
}
