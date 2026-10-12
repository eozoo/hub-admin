package com.cowave.hub.admin.domain.sys.entity.command;

import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class IssueCommentUpdate {

    /**
     * 评论id
     */
    @NotNull(message = "{admin.issue.comment.id.null}")
    private Long commentId;

    /**
     * 评论正文
     */
    @NotBlank(message = "{admin.issue.content.null}")
    @Size(max = 50000, message = "{admin.issue.content.length}")
    private String content;
}
