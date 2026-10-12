package com.cowave.hub.admin.domain.notice.entity.command;

import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeCommentSwitch {

    /**
     * 消息id
     */
    @NotNull(message = "{admin.notice.id.null}")
    private Long noticeId;

    /**
     * 允许评论和点赞
     */
    @NotNull(message = "{admin.notice.interaction.null}")
    private EnableStatus commentEnabled;
}
