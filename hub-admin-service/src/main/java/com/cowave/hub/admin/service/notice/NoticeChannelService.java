package com.cowave.hub.admin.service.notice;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeChannel;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTypeChannel;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeChannelPolicyUpdate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeChannelSave;
import com.cowave.hub.admin.domain.notice.entity.pto.NoticeMsgPto;
import com.cowave.hub.admin.domain.notice.entity.vo.NoticeMessageExportVo;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface NoticeChannelService {

    /**
     * 渠道配置列表
     */
    List<SysNoticeChannel> list(Long typeId);

    /**
     * 修改渠道配置
     */
    void update(NoticeChannelSave channelSave);

    /**
     * 获取渠道策略
     */
    SysNoticeTypeChannel getPolicy(Long typeId, NoticeChannelType channelType);

    /**
     * 修改渠道策略
     */
    void updatePolicy(NoticeChannelPolicyUpdate policyUpdate);

    /**
     * 渠道消息记录
     */
    Page<NoticeMsgPto> messageList(Long typeId, NoticeChannelType channelType, long pageIndex, long pageSize);

    /**
     * 导出渠道消息记录
     */
    List<NoticeMessageExportVo> messageExport(Long typeId, NoticeChannelType channelType);
}
