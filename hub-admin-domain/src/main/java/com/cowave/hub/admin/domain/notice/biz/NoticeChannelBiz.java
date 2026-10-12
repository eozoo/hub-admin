package com.cowave.hub.admin.domain.notice.biz;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeChannel;

/**
 * @author shanhuiming
 */
public interface NoticeChannelBiz {

    /**
     * 修改渠道配置
     */
    void update(SysNoticeChannel channel);

}
