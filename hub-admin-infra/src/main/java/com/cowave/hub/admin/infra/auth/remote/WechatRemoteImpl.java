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

import com.cowave.hub.admin.domain.auth.entity.SysAuthProvider;
import com.cowave.hub.admin.domain.auth.remote.WechatRemote;
import com.cowave.hub.admin.domain.auth.entity.bo.WechatIdentity;
import com.cowave.hub.admin.domain.auth.entity.bo.WechatUser;
import com.cowave.hub.admin.infra.auth.remote.client.WechatRemoteClient;
import com.cowave.zoo.http.client.response.HttpResponse;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import static com.cowave.zoo.http.client.constants.HttpCode.INTERNAL_SERVER_ERROR;
import static com.cowave.zoo.http.client.constants.HttpCode.FORBIDDEN;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class WechatRemoteImpl implements WechatRemote {
    private final WechatRemoteClient wechatRemoteClient;
    private final WechatTokenProvider wechatTokenProvider;

    @Override
    public WechatUser getUser(SysAuthProvider provider, String code) {
        // 获取企业配置和应用令牌
        String corpId = provider.getClientId();
        if (StringUtils.isBlank(corpId)) {
            throw new IllegalArgumentException("WeChat corpId is required");
        }
        String appToken = wechatTokenProvider.getToken(provider.getClientId(), provider.getClientSecret());

        // 授权码兑换企业成员身份
        HttpResponse<WechatIdentity> response = wechatRemoteClient.memberId(appToken, code);
        HttpAsserts.isTrue(response.isSuccess(),
                INTERNAL_SERVER_ERROR, "Wechat HTTP error: " + response.getStatus());
        WechatIdentity wechatIdentity = response.getBody();
        HttpAsserts.notNull(wechatIdentity, INTERNAL_SERVER_ERROR, "Empty Wechat response");
        wechatIdentity.checkError();
        String memberId = wechatIdentity.getUserId();
        // 企业微信只作为企业员工认证入口，非成员不能登录或绑定。
        HttpAsserts.notBlank(memberId, FORBIDDEN, "{admin.auth.enterprise.member.required}");

        // 查询企业成员详情
        HttpResponse<WechatUser> userResponse = wechatRemoteClient.member(appToken, memberId);
        HttpAsserts.isTrue(userResponse.isSuccess(),
                INTERNAL_SERVER_ERROR, "Wechat HTTP error: " + userResponse.getStatus());
        WechatUser user = userResponse.getBody();
        HttpAsserts.notNull(user, INTERNAL_SERVER_ERROR, "Empty Wechat response");
        user.checkError();

        // 补齐已确认的企业和成员标识
        user.setCorpId(corpId);
        user.setUserId(memberId);
        user.setName(StringUtils.defaultIfBlank(user.getName(), memberId));
        return user;
    }
}
