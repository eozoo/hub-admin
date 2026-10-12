package com.cowave.hub.admin.infra.notice.sender;

import com.cowave.hub.admin.domain.notice.entity.bo.NoticeSendBo;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.sender.NoticeChannelSender;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class SmsNoticeSender implements NoticeChannelSender {
    private final SmsAliyunSender aliyunSender;
    private final SmsTencentSender tencentSender;

    @Override
    public NoticeChannelType channelType() {
        return NoticeChannelType.SMS;
    }

    @Override
    public void send(NoticeSendBo sendBo) {
        // 避免重试时，将旧服务商的模板交给另一家发送
        HttpAsserts.equals(sendBo.getSmsProvider().getVal(), sendBo.getConfig().get("provider"),
                BAD_REQUEST, "{admin.notice.sms.provider.mismatch}");
        switch (sendBo.getSmsProvider()) {
            case ALIYUN:
                aliyunSender.send(sendBo);
                break;
            case TENCENT:
                tencentSender.send(sendBo);
                break;
            default:
                throw new IllegalArgumentException("Unsupported SMS provider");
        }
    }
}
