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
import com.cowave.zoo.http.client.annotation.HttpLine;
import com.cowave.zoo.http.client.annotation.HttpParam;
import com.cowave.zoo.http.client.response.HttpResponse;
import com.cowave.hub.admin.domain.auth.entity.bo.WechatToken;
import com.cowave.hub.admin.domain.auth.entity.bo.WechatIdentity;
import com.cowave.hub.admin.domain.auth.entity.bo.WechatUser;
import com.cowave.hub.admin.domain.auth.entity.bo.WechatSendResponse;
import com.cowave.hub.admin.domain.auth.entity.bo.WechatResponse;

import java.net.URI;
import java.util.Map;

/**
 * @author shanhuiming
 */
@HttpClient(readTimeout = 15000)
public interface WechatRemoteClient {

    /**
     * 应用令牌
     */
    @HttpLine("GET https://qyapi.weixin.qq.com/cgi-bin/gettoken?corpid={corpId}&corpsecret={corpSecret}")
    HttpResponse<WechatToken> appToken(@HttpParam("corpId") String corpId, @HttpParam("corpSecret") String corpSecret);

    /**
     * 授权成员标识
     */
    @HttpLine("GET https://qyapi.weixin.qq.com/cgi-bin/auth/getuserinfo?access_token={accessToken}&code={code}")
    HttpResponse<WechatIdentity> memberId(@HttpParam("accessToken") String accessToken, @HttpParam("code") String code);

    /**
     * 企业成员
     */
    @HttpLine("GET https://qyapi.weixin.qq.com/cgi-bin/user/get?access_token={accessToken}&userid={userId}")
    HttpResponse<WechatUser> member(@HttpParam("accessToken") String accessToken, @HttpParam("userId") String userId);

    /**
     * 群机器人消息
     */
    @HttpLine("POST")
    HttpResponse<WechatResponse> sendRobot(URI webhook, Map<String, Object> message);

    /**
     * 应用消息
     */
    @HttpLine("POST https://qyapi.weixin.qq.com/cgi-bin/message/send?access_token={accessToken}")
    HttpResponse<WechatSendResponse> sendMessage(@HttpParam("accessToken") String accessToken, Map<String, Object> message);
}
