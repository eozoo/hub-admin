package com.cowave.hub.admin.infra.notice.sender;

import com.cowave.hub.admin.domain.notice.entity.bo.SmsTencentResponse;
import com.cowave.zoo.http.client.annotation.HttpClient;
import com.cowave.zoo.http.client.annotation.HttpHeaders;
import com.cowave.zoo.http.client.annotation.HttpLine;
import com.cowave.zoo.http.client.annotation.HttpParam;
import com.cowave.zoo.http.client.response.HttpResponse;

/**
 * @author shanhuiming
 */
@HttpClient(readTimeout = 15000, encoder = SmsTencentEncoder.class)
public interface SmsTencentClient {

    /**
     * 发送短信
     */
    @HttpLine("POST https://sms.tencentcloudapi.com/")
    @HttpHeaders({"Content-Type: application/json",
            "Authorization: {authorization}",
            "X-TC-Action: SendSms", "X-TC-Version: 2021-01-11", "X-TC-Timestamp: {timestamp}", "X-TC-Region: {region}"})
    HttpResponse<SmsTencentResponse> send(@HttpParam("authorization") String authorization,
                                          @HttpParam("timestamp") long timestamp,
                                          @HttpParam("region") String region, String body);
}
