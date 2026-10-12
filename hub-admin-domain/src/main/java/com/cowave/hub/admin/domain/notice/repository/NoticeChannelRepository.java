package com.cowave.hub.admin.domain.notice.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeChannel;
import com.cowave.hub.admin.domain.notice.repository.facade.NoticeChannelRepositoryFacade;

/**
 * @author shanhuiming
 */
public interface NoticeChannelRepository extends NoticeChannelRepositoryFacade, IService<SysNoticeChannel> {

    /**
     * 修改渠道配置
     */
    void updateConfig(SysNoticeChannel channel);

}
