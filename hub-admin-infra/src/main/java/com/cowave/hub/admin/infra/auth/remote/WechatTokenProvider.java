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
package com.cowave.hub.admin.infra.auth.remote;

import com.cowave.hub.admin.infra.auth.remote.client.WechatRemoteClient;
import com.cowave.zoo.http.client.response.HttpResponse;
import com.cowave.zoo.framework.helper.redis.RedisHelper;
import com.cowave.hub.admin.domain.auth.entity.bo.WechatToken;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

import static com.cowave.hub.admin.domain.AdminRedisKeys.WECHAT_APP_TOKEN;

import static com.cowave.zoo.http.client.constants.HttpCode.INTERNAL_SERVER_ERROR;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class WechatTokenProvider {
    private final WechatRemoteClient wechatRemoteClient;
    private final RedisHelper redisHelper;

    public synchronized String getToken(String corpId, String corpSecret) {
        if (StringUtils.isAnyBlank(corpId, corpSecret)) {
            throw new IllegalArgumentException("Enterprise application credentials are required");
        }

        // 应用凭证作为key
        String credentials = DigestUtils.md5DigestAsHex((corpId + ":" + corpSecret).getBytes(StandardCharsets.UTF_8));
        String key = WECHAT_APP_TOKEN.formatted(credentials);
        String token = redisHelper.getValue(key);
        if (token != null) {
            return token;
        }

        // 应用凭证兑换令牌
        HttpResponse<WechatToken> responseResponse = wechatRemoteClient.appToken(corpId, corpSecret);
        HttpAsserts.isTrue(responseResponse.isSuccess(),
                INTERNAL_SERVER_ERROR, "Wechat HTTP error: " + responseResponse.getStatus());
        WechatToken response = responseResponse.getBody();
        HttpAsserts.notNull(response, INTERNAL_SERVER_ERROR, "Empty Wechat response");
        response.checkError();
        HttpAsserts.notBlank(response.getAccessToken(),
                INTERNAL_SERVER_ERROR, "Wechat response is missing access_token");
        token = response.getAccessToken();

        // 提前60秒失效，避免使用即将过期的令牌发起请求
        long cacheSeconds = (response.getExpiresIn() == null ? 7200 : response.getExpiresIn()) - 60;
        if (cacheSeconds > 0) {
            redisHelper.putExpire(key, token, cacheSeconds, TimeUnit.SECONDS);
        }
        return token;
    }
}
