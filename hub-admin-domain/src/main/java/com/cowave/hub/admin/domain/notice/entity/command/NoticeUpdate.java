package com.cowave.hub.admin.domain.notice.entity.command;

import com.cowave.hub.admin.domain.notice.entity.SysNotice;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeUpdate extends NoticeCreate {

    /**
     * 消息id
     */
    @NotNull(message = "{admin.notice.id.null}")
    private Long noticeId;

    @Override
    public SysNotice newNotice() {
        SysNotice notice = super.newNotice();
        notice.setNoticeId(noticeId);
        return notice;
    }
}
