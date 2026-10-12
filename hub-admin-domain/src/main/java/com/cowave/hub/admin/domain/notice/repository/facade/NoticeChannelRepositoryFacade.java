package com.cowave.hub.admin.domain.notice.repository.facade;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeChannel;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface NoticeChannelRepositoryFacade {

    /**
     * 渠道配置列表
     */
    List<SysNoticeChannel> queryList(Integer tenantId, Long typeId);

    /**
     * 按类型查询渠道
     */
    SysNoticeChannel queryByType(Integer tenantId, Long typeId, NoticeChannelType channelType);
}
