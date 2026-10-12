package com.cowave.hub.admin.domain.notice.entity.command;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeChannel;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeChannelSave {

    /**
     * 类型id
     */
    @NotNull(message = "{admin.notice.type.id.null}")
    private Long typeId;

    /**
     * 渠道类型
     */
    @NotNull(message = "{admin.notice.channel.type.null}")
    private NoticeChannelType channelType;

    /**
     * 启用状态
     */
    @NotNull(message = "{admin.notice.status.null}")
    private EnableStatus status;

    /**
     * 渠道配置
     */
    private Map<String, Object> configJson;

    public SysNoticeChannel newChannel() {
        SysNoticeChannel channel = new SysNoticeChannel();
        channel.setTypeId(typeId);
        channel.setChannelType(channelType);
        channel.setStatus(status);
        channel.setConfigJson(configJson);
        return channel;
    }
}
