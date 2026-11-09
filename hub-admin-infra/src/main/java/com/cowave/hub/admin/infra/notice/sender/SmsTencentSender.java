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
import com.cowave.hub.admin.domain.notice.entity.bo.SmsTencentResponse;
import com.cowave.zoo.http.client.response.HttpResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class SmsTencentSender {
    private final SmsTencentClient tencentClient;
    private final ObjectMapper objectMapper;

    public void send(NoticeSendBo sendBo) {
        Map<String, Object> config = sendBo.getConfig();
        String secretId = (String) config.get("accessKey");
        String secretKey = (String) config.get("secret");
        String appId = (String) config.get("sdkAppId");
        String signName = (String) config.get("signName");
        if (StringUtils.isAnyBlank(secretId, secretKey, appId, signName)) {
            throw new IllegalArgumentException("Tencent SMS credentials, SdkAppId and signature are required");
        }
        // 腾讯云按位置接收变量，显式按序号展开
        List<String> values = new ArrayList<>();
        Map<String, Object> params = sendBo.getContentParams() == null ? Map.of() : sendBo.getContentParams();
        for (int index = 1; index <= params.size(); index++) {
            values.add(Objects.toString(params.get(String.valueOf(index)), null));
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("PhoneNumberSet", List.of(sendBo.getRecipient()));
        payload.put("SmsSdkAppId", appId);
        payload.put("SignName", signName);
        payload.put("TemplateId", sendBo.getSmsTemplateId());
        payload.put("TemplateParamSet", values);
        // 对实际发送的JSON正文计算TC3签名
        long timestamp = Instant.now().getEpochSecond();
        String date = Instant.ofEpochSecond(timestamp).atOffset(ZoneOffset.UTC).toLocalDate().toString();
        String body;
        String authorization;
        try {
            body = objectMapper.writeValueAsString(payload);
            String headers = "content-type:application/json\nhost:sms.tencentcloudapi.com\n";
            String canonical = "POST\n/\n\n" + headers + "\ncontent-type;host\n" + sha256(body);
            String scope = date + "/sms/tc3_request";
            String toSign = "TC3-HMAC-SHA256\n" + timestamp + "\n" + scope + "\n" + sha256(canonical);
            byte[] dateKey = hmac(("TC3" + secretKey).getBytes(StandardCharsets.UTF_8), date);
            byte[] serviceKey = hmac(dateKey, "sms");
            byte[] signingKey = hmac(serviceKey, "tc3_request");
            String signature = HexFormat.of().formatHex(hmac(signingKey, toSign));
            authorization = "TC3-HMAC-SHA256 Credential=" + secretId + "/" + scope
                    + ", SignedHeaders=content-type;host, Signature=" + signature;
        } catch (GeneralSecurityException | JsonProcessingException exception) {
            throw new IllegalStateException("Cannot sign Tencent SMS request", exception);
        }
        // 发送平台短信
        HttpResponse<SmsTencentResponse> response = tencentClient.send(authorization, timestamp,
                StringUtils.defaultIfBlank((String) config.get("region"), "ap-guangzhou"), body);
        if (!response.isSuccess() || response.getBody() == null || response.getBody().getResponse() == null) {
            throw new IllegalStateException("Tencent SMS HTTP response is invalid");
        }
        SmsTencentResponse.Result result = response.getBody().getResponse();
        if (result.getError() != null) {
            throw new IllegalStateException("Tencent SMS error: " + result.getError().getCode());
        }
        // HTTP 成功不代表短信已受理，逐条检查平台发送结果
        if (result.getStatuses() == null
                || result.getStatuses().size() != 1 || !"Ok".equals(result.getStatuses().get(0).getCode())) {
            String code = result.getStatuses() == null
                    || result.getStatuses().isEmpty() ? "EmptyStatus" : result.getStatuses().get(0).getCode();
            throw new IllegalStateException("Tencent SMS send error: " + code);
        }
    }

    private String sha256(String value) throws GeneralSecurityException {
        return HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
    }

    private byte[] hmac(byte[] key, String value) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
    }
}
