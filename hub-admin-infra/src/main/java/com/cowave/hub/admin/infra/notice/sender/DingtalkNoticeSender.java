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
package com.cowave.hub.admin.infra.notice.sender;

import com.cowave.hub.admin.domain.notice.entity.bo.NoticeSendBo;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.enums.NoticeContentFormat;
import com.cowave.hub.admin.domain.notice.enums.NoticeRecipientType;
import com.cowave.hub.admin.domain.notice.sender.NoticeChannelSender;
import com.cowave.hub.admin.infra.auth.remote.client.DingtalkRemoteClient;
import com.cowave.hub.admin.infra.auth.remote.DingtalkTokenProvider;
import com.cowave.hub.admin.domain.auth.entity.bo.DingtalkResponse;
import com.cowave.zoo.http.client.response.HttpResponse;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.hub.admin.domain.auth.entity.SysAuthProvider;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Base64;
import java.util.Map;

import static com.cowave.zoo.http.client.constants.HttpCode.INTERNAL_SERVER_ERROR;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class DingtalkNoticeSender implements NoticeChannelSender {
    private final DingtalkRemoteClient dingtalkRemoteClient;
    private final DingtalkTokenProvider tokenProvider;

    @Override
    public NoticeChannelType channelType() {
        return NoticeChannelType.DINGTALK;
    }

    @Override
    public void send(NoticeSendBo sendBo) {
        boolean group = NoticeRecipientType.WEBHOOK.getVal().equals(sendBo.getConfig().get("recipientType"));
        // 按内容格式组装钉钉消息，普通文本去除富文本标签
        Map<String, Object> message;
        if (sendBo.getContentFormat() == NoticeContentFormat.CARD) {
            // title 用于会话摘要，卡片正文同时包含标题，保持预览与实际内容一致。
            String cardText = "### " + sendBo.getTitle() + "\n\n" + sendBo.getContent();
            if (group) {
                message = Map.of("msgtype", "actionCard", "actionCard", Map.of(
                        "title", sendBo.getTitle(), "text", cardText,
                        "singleTitle", sendBo.getButtonText(), "singleURL", sendBo.getButtonUrl()));
            } else {
                message = Map.of("msgtype", "action_card", "action_card", Map.of(
                        "title", sendBo.getTitle(), "markdown", cardText,
                        "single_title", sendBo.getButtonText(), "single_url", sendBo.getButtonUrl()));
            }
        } else if (sendBo.getContentFormat() == NoticeContentFormat.MARKDOWN) {
            message = Map.of("msgtype", "markdown",
                    "markdown", Map.of("title", sendBo.getTitle(), "text", sendBo.getContent()));
        } else {
            message = Map.of("msgtype", "text",
                    "text", Map.of("content", sendBo.getTitle() + "\n" + sendBo.plainContent()));
        }

        // 群消息
        if (group) {
            URI uri = URI.create((String) sendBo.getConfig().get("webhook"));
            // 只允许钉钉机器人官方地址，避免调用目标变成任意服务器。
            if (!"https".equals(uri.getScheme()) || !"oapi.dingtalk.com".equals(uri.getHost())
                    || !"/robot/send".equals(uri.getPath()) || uri.getUserInfo() != null || uri.getPort() != -1) {
                throw new IllegalArgumentException("Invalid DingTalk robot webhook");
            }
            // 配置加签密钥时附带时间戳与签名
            String url = uri.toString();
            String secret = (String) sendBo.getConfig().get("secret");
            if (StringUtils.isNotBlank(secret)) {
                long timestamp = System.currentTimeMillis();
                try {
                    Mac mac = Mac.getInstance("HmacSHA256");
                    mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
                    String signature = Base64.getEncoder().encodeToString(
                            mac.doFinal((timestamp + "\n" + secret).getBytes(StandardCharsets.UTF_8)));
                    url = UriComponentsBuilder.fromUri(uri).replaceQueryParam("timestamp", timestamp)
                            .replaceQueryParam("sign", "{signature}").encode().buildAndExpand(signature).toUriString();
                } catch (GeneralSecurityException exception) {
                    throw new IllegalStateException("Cannot sign DingTalk webhook", exception);
                }
            }
            // 发送
            HttpResponse<DingtalkResponse<Void>> robotResponse = dingtalkRemoteClient.sendRobot(URI.create(url), message);
            HttpAsserts.isTrue(robotResponse.isSuccess(),
                    INTERNAL_SERVER_ERROR, "Dingtalk HTTP error: " + robotResponse.getStatus());
            DingtalkResponse<Void> robotResult = robotResponse.getBody();
            HttpAsserts.notNull(robotResult, INTERNAL_SERVER_ERROR, "Empty Dingtalk response");
            robotResult.checkError();
            return;
        }

        // 个人消息
        SysAuthProvider provider = sendBo.getAuthProvider();
        Long agentId = provider.getAgentId();
        HttpAsserts.notNull(agentId, INTERNAL_SERVER_ERROR, "{admin.notice.channel.config.invalid}");
        String token = tokenProvider.getToken(provider.getClientId(), provider.getClientSecret());
        HttpResponse<DingtalkResponse<Void>> messageResponse = dingtalkRemoteClient.sendMessage(token,
                Map.of("agent_id", agentId, "userid_list", sendBo.getRecipient(), "msg", message));
        HttpAsserts.isTrue(messageResponse.isSuccess(),
                INTERNAL_SERVER_ERROR, "Dingtalk HTTP error: " + messageResponse.getStatus());
        DingtalkResponse<Void> messageResult = messageResponse.getBody();
        HttpAsserts.notNull(messageResult, INTERNAL_SERVER_ERROR, "Empty Dingtalk response");
        messageResult.checkError();
    }
}
