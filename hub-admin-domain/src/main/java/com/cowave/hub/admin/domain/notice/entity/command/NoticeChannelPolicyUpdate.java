package com.cowave.hub.admin.domain.notice.entity.command;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeTypeChannel;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.enums.NoticeRecordMode;
import com.cowave.hub.admin.domain.notice.enums.NoticeRetryPolicy;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeChannelPolicyUpdate {

    /**
     * 类型ID
     */
    @NotNull(message = "{admin.notice.type.id.null}")
    private Long typeId;

    /**
     * 渠道类型
     */
    @NotNull(message = "{admin.notice.channel.type.null}")
    private NoticeChannelType channelType;

    /**
     * 失败是否重试
     */
    @NotNull(message = "{admin.notice.retry.enabled.null}")
    private Boolean retryEnabled;

    /**
     * 记录策略
     */
    @NotNull(message = "{admin.notice.record.mode.invalid}")
    private NoticeRecordMode recordMode;

    /**
     * 最大重试次数，不含首次投递
     */
    @NotNull(message = "{admin.notice.retry.max.null}")
    @Min(value = 1, message = "{admin.notice.retry.max.invalid}")
    @Max(value = 10, message = "{admin.notice.retry.max.invalid}")
    private Integer maxRetries;

    /**
     * 首次重试间隔（秒）
     */
    @NotNull(message = "{admin.notice.retry.policy.invalid}")
    @Min(value = 1, message = "{admin.notice.retry.policy.invalid}")
    @Max(value = 86400, message = "{admin.notice.retry.policy.invalid}")
    private Integer retryInterval;

    /**
     * 退避策略
     */
    @NotNull(message = "{admin.notice.retry.policy.invalid}")
    private NoticeRetryPolicy retryPolicy;

    public SysNoticeTypeChannel newTypeChannel() {
        SysNoticeTypeChannel channel = new SysNoticeTypeChannel();
        channel.setTypeId(typeId);
        channel.setChannelType(channelType);
        channel.setRetryEnabled(retryEnabled);
        channel.setRecordMode(recordMode);
        channel.setMaxRetries(maxRetries);
        channel.setRetryInterval(retryInterval);
        channel.setRetryPolicy(retryPolicy);
        return channel;
    }
}
