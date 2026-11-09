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
