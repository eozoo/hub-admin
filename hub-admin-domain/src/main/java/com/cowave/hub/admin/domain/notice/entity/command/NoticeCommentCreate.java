package com.cowave.hub.admin.domain.notice.entity.command;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeComment;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeCommentCreate {

    /**
     * 消息id
     */
    @NotNull(message = "{admin.notice.id.null}")
    private Long noticeId;

    /**
     * 回复评论id，空值表示新评论
     */
    @Positive(message = "{admin.notice.comment.parent.invalid}")
    private Long parentId;

    /**
     * 评论内容
     */
    @NotBlank(message = "{admin.notice.comment.content.null}")
    @Size(max = 2000, message = "{admin.notice.comment.content.length}")
    private String content;

    public SysNoticeComment newComment() {
        SysNoticeComment comment = new SysNoticeComment();
        comment.setNoticeId(noticeId);
        comment.setContent(content.trim());
        return comment;
    }
}
