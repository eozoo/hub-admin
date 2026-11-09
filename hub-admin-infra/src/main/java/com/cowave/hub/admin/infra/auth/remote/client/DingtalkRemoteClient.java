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
package com.cowave.hub.admin.infra.auth.remote.client;

import com.cowave.zoo.http.client.annotation.HttpClient;
import com.cowave.zoo.http.client.annotation.HttpHeaders;
import com.cowave.zoo.http.client.annotation.HttpLine;
import com.cowave.zoo.http.client.annotation.HttpParam;
import com.cowave.zoo.http.client.response.HttpResponse;
import com.cowave.hub.admin.domain.auth.entity.bo.DingtalkToken;
import com.cowave.hub.admin.domain.auth.entity.bo.DingtalkUser;
import com.cowave.hub.admin.domain.auth.entity.bo.DingtalkResponse;

import java.net.URI;
import java.util.Map;

/**
 * @author shanhuiming
 */
@HttpClient(readTimeout = 15000)
public interface DingtalkRemoteClient {

    /**
     * 应用令牌
     */
    @HttpLine("POST https://api.dingtalk.com/v1.0/oauth2/accessToken")
    HttpResponse<DingtalkToken> appToken(Map<String, Object> credentials);

    /**
     * 授权码兑换用户令牌
     */
    @HttpLine("POST https://api.dingtalk.com/v1.0/oauth2/userAccessToken")
    HttpResponse<DingtalkToken> userToken(Map<String, Object> authorization);

    /**
     * 授权用户
     */
    @HttpHeaders("x-acs-dingtalk-access-token: {accessToken}")
    @HttpLine("GET https://api.dingtalk.com/v1.0/contact/users/me")
    HttpResponse<DingtalkUser> user(@HttpParam("accessToken") String accessToken);

    /**
     * 企业成员标识
     */
    @HttpLine("POST https://oapi.dingtalk.com/topapi/user/getbyunionid?access_token={accessToken}")
    HttpResponse<DingtalkResponse<DingtalkUser>> memberId(@HttpParam("accessToken") String accessToken, Map<String, Object> unionId);

    /**
     * 企业成员
     */
    @HttpLine("POST https://oapi.dingtalk.com/topapi/v2/user/get?access_token={accessToken}")
    HttpResponse<DingtalkResponse<DingtalkUser>> member(@HttpParam("accessToken") String accessToken, Map<String, Object> userId);

    /**
     * 群机器人消息
     */
    @HttpLine("POST")
    HttpResponse<DingtalkResponse<Void>> sendRobot(URI webhook, Map<String, Object> message);

    /**
     * 应用消息
     */
    @HttpLine("POST https://oapi.dingtalk.com/topapi/message/corpconversation/asyncsend_v2?access_token={accessToken}")
    HttpResponse<DingtalkResponse<Void>> sendMessage(@HttpParam("accessToken") String accessToken, Map<String, Object> message);
}
