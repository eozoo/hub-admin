package com.cowave.hub.admin.domain.notice.sender;

import com.cowave.hub.admin.domain.notice.entity.bo.NoticeSendBo;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;

/**
 * @author shanhuiming
 */
public interface NoticeChannelSender {

    /**
     * 支持的渠道
     */
    NoticeChannelType channelType();

    /**
     * 发送
     */
    void send(NoticeSendBo sendBo);
}
