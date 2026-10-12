package com.cowave.hub.admin.domain.sys.entity.command;

import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Positive;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class IssueCommentCreate {

    /**
     * 问题id
     */
    @NotNull(message = "{admin.issue.id.null}")
    private Long issueId;

    /**
     * 回复的评论id，空值表示新评论
     */
    @Positive(message = "{admin.issue.comment.parent.invalid}")
    private Long parentId;

    /**
     * 评论正文
     */
    @NotBlank(message = "{admin.issue.content.null}")
    @Size(max = 50000, message = "{admin.issue.content.length}")
    private String content;
}
