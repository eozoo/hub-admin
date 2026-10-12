package com.cowave.hub.admin.infra.notice.sender;

import com.cowave.zoo.http.client.annotation.HttpClient;
import com.cowave.zoo.http.client.annotation.HttpLine;
import com.cowave.zoo.http.client.annotation.HttpParamMap;
import com.cowave.zoo.http.client.response.HttpResponse;
import com.cowave.hub.admin.domain.notice.entity.bo.SmsAliyunResponse;

import java.util.Map;

/**
 * @author shanhuiming
 */
@HttpClient(readTimeout = 15000)
public interface SmsAliyunClient {

    /**
     * 发送短信
     */
    @HttpLine("GET https://dysmsapi.aliyuncs.com/")
    HttpResponse<SmsAliyunResponse> send(@HttpParamMap Map<String, String> parameters);
}
