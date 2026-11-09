/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0.txt
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and limitations under the License.
 */
package com.cowave.hub.admin.domain.notice.biz.impl;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeTypeChannel;
import com.cowave.hub.admin.domain.notice.enums.NoticeRecordMode;
import com.cowave.hub.admin.domain.notice.biz.NoticeChannelBiz;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeChannel;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import com.cowave.hub.admin.domain.notice.repository.NoticeChannelRepository;
import com.cowave.hub.admin.domain.notice.repository.NoticeTypeRepository;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.enums.NoticeRecipientType;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.zoo.http.client.asserts.HttpHintException;
import lombok.RequiredArgsConstructor;
import java.net.URI;
import java.util.Map;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.stereotype.Component;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class NoticeChannelBizImpl implements NoticeChannelBiz {
    private final NoticeChannelRepository channelRepository;
    private final NoticeTypeRepository typeRepository;

    @Override
    public void update(SysNoticeChannel channel) {
        // 企业渠道启用时，群机器人需要使用官方地址和有效令牌
        if (channel.getStatus() == EnableStatus.ENABLE
                && (channel.getChannelType() == NoticeChannelType.DINGTALK || channel.getChannelType() == NoticeChannelType.WECHAT)) {
            Map<String, Object> config = channel.getConfigJson();
            HttpAsserts.notNull(config, BAD_REQUEST, "{admin.notice.channel.config.invalid}");
            Object recipientType = config.get("recipientType");
            HttpAsserts.isTrue(NoticeRecipientType.USER.getVal().equals(recipientType)
                            || NoticeRecipientType.WEBHOOK.getVal().equals(recipientType),
                    BAD_REQUEST, "{admin.notice.channel.config.invalid}");
            if (channel.isGroup()) {
                String webhook = (String) config.get("webhook");
                HttpAsserts.notBlank(webhook, BAD_REQUEST, "{admin.notice.channel.webhook.invalid}");
                URI uri;
                try {
                    uri = URI.create(webhook);
                } catch (IllegalArgumentException exception) {
                    throw new HttpHintException(BAD_REQUEST, "{admin.notice.channel.webhook.invalid}");
                }
                // url地址校验
                boolean dingtalk = channel.getChannelType() == NoticeChannelType.DINGTALK;
                String host = dingtalk ? "oapi.dingtalk.com" : "qyapi.weixin.qq.com";
                String path = dingtalk ? "/robot/send" : "/cgi-bin/webhook/send";
                HttpAsserts.isTrue("https".equals(uri.getScheme())
                                && host.equals(uri.getHost()) && path.equals(uri.getPath())
                                && uri.getPort() == -1 && uri.getUserInfo() == null,
                        BAD_REQUEST, "{admin.notice.channel.webhook.invalid}");
                String token = UriComponentsBuilder.fromUri(uri).build()
                        .getQueryParams().getFirst(dingtalk ? "access_token" : "key");
                HttpAsserts.notBlank(token, BAD_REQUEST, "{admin.notice.channel.webhook.invalid}");
            }
        }

        if (channel.getStatus() == EnableStatus.ENABLE && channel.getChannelType() == NoticeChannelType.SMS) {
            Map<String, Object> config = channel.getConfigJson();
            Object provider = config == null ? null : config.get("provider");
            HttpAsserts.isTrue("aliyun".equals(provider) || "tencent".equals(provider),
                    BAD_REQUEST, "{admin.notice.channel.config.invalid}");
        }

        SysNoticeType noticeType = typeRepository.queryById(channel.getTenantId(), channel.getTypeId());
        HttpAsserts.isTrue(noticeType != null && noticeType.getIsDeleted() == 0,
                BAD_REQUEST, "{admin.notice.type.not.exist}");
        channel.setChannelName(channel.getChannelType().getDesc());
        // 没有配置过则保存，有则更新
        SysNoticeChannel preChannel = channelRepository.queryByType(
                channel.getTenantId(), channel.getTypeId(), channel.getChannelType());
        if (preChannel == null) {
            channelRepository.save(channel);
            return;
        }
        channelRepository.updateConfig(channel);
    }


    @Override
    public void updatePolicy(SysNoticeTypeChannel channel) {
        // 重试依赖失败记录，选择不记录时不能启用重试
        HttpAsserts.isTrue(!channel.getRetryEnabled() || channel.getRecordMode() != NoticeRecordMode.NONE,
                BAD_REQUEST, "{admin.notice.retry.record.required}");
        Integer tenantId = channel.getTenantId();
        Long typeId = channel.getTypeId();
        SysNoticeType noticeType = typeRepository.queryById(tenantId, typeId);
        HttpAsserts.isTrue(noticeType != null && noticeType.getIsDeleted() == 0,
                BAD_REQUEST, "{admin.notice.type.not.exist}");
        if (noticeType.isRegisterCaptcha()) {
            // 验证码由注册流程同步发送，不可以重试
            HttpAsserts.isFalse(channel.getRetryEnabled(),
                    BAD_REQUEST, "{admin.notice.captcha.retry.unsupported}");
        }
        // 保存或更新
        SysNoticeTypeChannel preChannel = channelRepository.queryPolicy(tenantId, typeId, channel.getChannelType());
        if (preChannel == null) {
            channelRepository.createPolicy(channel);
        } else {
            channelRepository.updatePolicy(channel);
        }
    }
}
