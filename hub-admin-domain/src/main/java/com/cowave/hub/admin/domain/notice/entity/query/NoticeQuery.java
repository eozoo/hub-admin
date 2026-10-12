package com.cowave.hub.admin.domain.notice.entity.query;

import com.cowave.hub.admin.domain.notice.enums.NoticePriority;
import com.cowave.hub.admin.domain.notice.enums.NoticeStatus;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeQuery {

    /**
     * 标题关键词
     */
    private String keyword;

    /**
     * 消息状态
     */
    private NoticeStatus noticeStatus;

    /**
     * 优先级
     */
    private NoticePriority noticePriority;
}
