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
import com.cowave.zoo.http.client.response.HttpResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.cowave.hub.admin.domain.notice.entity.bo.SmsAliyunResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class SmsAliyunSender {
    private final SmsAliyunClient aliyunClient;
    private final ObjectMapper objectMapper;

    public void send(NoticeSendBo sendBo) {
        Map<String, Object> config = sendBo.getConfig();
        String accessKey = (String) config.get("accessKey");
        String secret = (String) config.get("secret");
        String signName = (String) config.get("signName");
        String templateCode = sendBo.getSmsTemplateId();
        if (StringUtils.isAnyBlank(accessKey, secret, signName, templateCode)) {
            throw new IllegalArgumentException("Aliyun SMS credentials, signature and approved template are required");
        }
        // 阿里云公共参数和选定模板的发送参数
        Map<String, String> parameters = new TreeMap<>();
        parameters.put("AccessKeyId", accessKey);
        parameters.put("Action", "SendSms");
        parameters.put("Format", "JSON");
        parameters.put("Version", "2017-05-25");
        parameters.put("RegionId", "cn-hangzhou");
        parameters.put("SignatureMethod", "HMAC-SHA1");
        parameters.put("SignatureVersion", "1.0");
        parameters.put("SignatureNonce", UUID.randomUUID().toString());
        parameters.put("Timestamp", Instant.now().truncatedTo(ChronoUnit.SECONDS).toString());
        parameters.put("PhoneNumbers", sendBo.getRecipient());
        parameters.put("SignName", signName);
        parameters.put("TemplateCode", templateCode);
        // 请求签名
        try {
            parameters.put("TemplateParam", objectMapper.writeValueAsString(
                    sendBo.getContentParams() == null ? Map.of() : sendBo.getContentParams()));
            String canonical = parameters.entrySet().stream().map(
                    entry -> encode(entry.getKey()) + "=" + encode(entry.getValue()))
                    .collect(Collectors.joining("&"));
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec((secret + "&").getBytes(StandardCharsets.UTF_8), "HmacSHA1"));
            String signature = Base64.getEncoder().encodeToString(
                    mac.doFinal(("GET&%2F&" + encode(canonical)).getBytes(StandardCharsets.UTF_8)));
            parameters.put("Signature", signature);
        } catch (GeneralSecurityException | JsonProcessingException exception) {
            throw new IllegalStateException("Cannot sign Aliyun SMS request", exception);
        }
        // 发送平台短信
        HttpResponse<SmsAliyunResponse> result = aliyunClient.send(parameters);
        if (!result.isSuccess()) {
            throw new IllegalStateException("Aliyun SMS HTTP error: " + result.getStatus());
        }
        SmsAliyunResponse response = result.getBody();
        if (response == null) {
            throw new IllegalStateException("Empty Aliyun SMS response");
        }
        if (!"OK".equals(response.getCode())) {
            throw new IllegalStateException("Aliyun SMS error: " + response.getCode());
        }
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8)
                .replace("+", "%20")
                .replace("*", "%2A")
                .replace("%7E", "~");
    }
}
