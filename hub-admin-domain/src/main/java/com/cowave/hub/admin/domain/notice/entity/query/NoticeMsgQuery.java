package com.cowave.hub.admin.domain.notice.entity.query;

import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.enums.NoticeReadStatus;
import com.cowave.hub.admin.domain.notice.enums.NoticeStatus;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeMsgQuery {

    /**
     * 类型id
     */
    private Long typeId;

    /**
     * 渠道类型
     */
    private NoticeChannelType channelType;

    /**
     * 消息状态
     */
    private NoticeStatus noticeStatus;

    /**
     * 消息是否删除
     */
    private Integer noticeDeleted;

    /**
     * 接收记录是否删除
     */
    private Integer deleteStatus;

    /**
     * 关键词
     */
    private String keyword;

    /**
     * 阅读状态
     */
    private NoticeReadStatus readStatus;
}
