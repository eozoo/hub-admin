package com.cowave.hub.admin.domain.sys.entity.command;

import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.NotNull;
import com.cowave.hub.admin.domain.sys.enums.IssueReactionTarget;
import com.cowave.hub.admin.domain.sys.enums.IssueReactionType;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class IssueReactionUpdate {

    /**
     * 问题id
     */
    @NotNull(message = "{admin.issue.id.null}")
    private Long issueId;

    /**
     * 目标类型
     */
    @NotNull(message = "{admin.issue.reaction.target.null}")
    private IssueReactionTarget targetType;

    /**
     * 问题或评论id
     */
    @NotNull(message = "{admin.issue.reaction.target.null}")
    private Long targetId;

    /**
     * 评价操作
     */
    @NotNull(message = "{admin.issue.reaction.type.null}")
    private IssueReactionType reactionType;
}
