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
import com.cowave.hub.admin.infra.auth.remote.client.WechatRemoteClient;
import com.cowave.hub.admin.infra.auth.remote.WechatTokenProvider;
import com.cowave.hub.admin.domain.auth.entity.bo.WechatResponse;
import com.cowave.zoo.http.client.response.HttpResponse;
import com.cowave.hub.admin.domain.auth.entity.bo.WechatSendResponse;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.hub.admin.domain.auth.entity.SysAuthProvider;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;

import static com.cowave.zoo.http.client.constants.HttpCode.INTERNAL_SERVER_ERROR;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class WechatNoticeSender implements NoticeChannelSender {
    private final WechatRemoteClient wechatRemoteClient;
    private final WechatTokenProvider tokenProvider;

    @Override
    public NoticeChannelType channelType() {
        return NoticeChannelType.WECHAT;
    }

    @Override
    public void send(NoticeSendBo sendBo) {
        // 按内容格式组装企业微信消息，普通文本去除富文本标签
        Map<String, Object> message = new LinkedHashMap<>();
        if (sendBo.getContentFormat() == NoticeContentFormat.CARD) {
            message.put("msgtype", "template_card");
            message.put("template_card", Map.of(
                    "card_type", "text_notice",
                    "main_title", Map.of("title", sendBo.getTitle()),
                    "sub_title_text", sendBo.getContent(),
                    "jump_list", List.of(Map.of("type", 1, "title", sendBo.getButtonText(), "url", sendBo.getButtonUrl())),
                    "card_action", Map.of("type", 1, "url", sendBo.getButtonUrl())));
        } else {
            String type = sendBo.getContentFormat() == NoticeContentFormat.MARKDOWN ? "markdown" : "text";
            message.put("msgtype", type);
            message.put(type, Map.of("content", sendBo.getTitle()
                    + "\n" + ("markdown".equals(type) ? sendBo.getContent() : sendBo.plainContent())));
        }

        // 群消息
        if (NoticeRecipientType.WEBHOOK.getVal().equals(sendBo.getConfig().get("recipientType"))) {
            URI uri = URI.create((String) sendBo.getConfig().get("webhook"));
            if (!"https".equals(uri.getScheme()) || !"qyapi.weixin.qq.com".equals(uri.getHost())
                    || !"/cgi-bin/webhook/send".equals(uri.getPath()) || uri.getUserInfo() != null || uri.getPort() != -1) {
                throw new IllegalArgumentException("Invalid WeCom robot webhook");
            }
            HttpResponse<WechatResponse> robotResponse = wechatRemoteClient.sendRobot(uri, message);
            HttpAsserts.isTrue(robotResponse.isSuccess(),
                    INTERNAL_SERVER_ERROR, "Wechat HTTP error: " + robotResponse.getStatus());
            WechatResponse robotResult = robotResponse.getBody();
            HttpAsserts.notNull(robotResult, INTERNAL_SERVER_ERROR, "Empty Wechat response");
            robotResult.checkError();
            return;
        }

        // 个人消息
        SysAuthProvider provider = sendBo.getAuthProvider();
        Long agentId = provider.getAgentId();
        HttpAsserts.notNull(agentId, INTERNAL_SERVER_ERROR, "{admin.notice.channel.config.invalid}");
        String token = tokenProvider.getToken(provider.getClientId(), provider.getClientSecret());
        message.put("agentid", agentId);
        message.put("touser", sendBo.getRecipient());
        HttpResponse<WechatSendResponse> responseResponse = wechatRemoteClient.sendMessage(token, message);
        HttpAsserts.isTrue(responseResponse.isSuccess(),
                INTERNAL_SERVER_ERROR, "Wechat HTTP error: " + responseResponse.getStatus());
        WechatSendResponse response = responseResponse.getBody();
        HttpAsserts.notNull(response, INTERNAL_SERVER_ERROR, "Empty Wechat response");
        response.checkError();
        // 企业微信可能返回成功码，但同时列出未送达的成员，不能将其算作成功
        if (StringUtils.isNotBlank(response.getInvalidUser()) || StringUtils.isNotBlank(response.getUnlicensedUser())) {
            throw new IllegalStateException("WeCom member is invalid or not licensed");
        }
    }
}
