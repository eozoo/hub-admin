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
import com.cowave.hub.admin.domain.auth.remote.DingtalkRemote;
import com.cowave.hub.admin.domain.auth.entity.bo.DingtalkToken;
import com.cowave.hub.admin.domain.auth.entity.bo.DingtalkUser;
import com.cowave.hub.admin.domain.auth.entity.bo.DingtalkResponse;
import com.cowave.hub.admin.infra.auth.remote.client.DingtalkRemoteClient;
import com.cowave.zoo.http.client.response.HttpResponse;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import java.util.Map;

import static com.cowave.zoo.http.client.constants.HttpCode.INTERNAL_SERVER_ERROR;
import static com.cowave.zoo.http.client.constants.HttpCode.FORBIDDEN;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class DingtalkRemoteImpl implements DingtalkRemote {
    private final DingtalkRemoteClient dingtalkRemoteClient;
    private final DingtalkTokenProvider dingtalkTokenProvider;

    @Override
    public DingtalkUser getUser(SysAuthProvider provider, String code) {
        // 获取企业配置和应用令牌
        String corpId = provider.getCorpId();
        if (StringUtils.isBlank(corpId)) {
            throw new IllegalArgumentException("DingTalk corpId is required");
        }
        String appToken = dingtalkTokenProvider.getToken(provider.getClientId(), provider.getClientSecret());

        // 授权码兑换用户令牌，并确认授权所属企业
        HttpResponse<DingtalkToken> tokenResponse = dingtalkRemoteClient.userToken(
                Map.of("clientId", provider.getClientId(), "clientSecret", provider.getClientSecret(),
                        "code", code, "grantType", "authorization_code"));
        HttpAsserts.isTrue(tokenResponse.isSuccess(), INTERNAL_SERVER_ERROR, "Dingtalk HTTP error: " + tokenResponse.getStatus());
        DingtalkToken token = tokenResponse.getBody();
        HttpAsserts.notNull(token, INTERNAL_SERVER_ERROR, "Empty Dingtalk response");
        token.checkError();
        if (token.getCorpId() != null && !corpId.equals(token.getCorpId())) {
            throw new IllegalStateException("DingTalk authorization belongs to another enterprise");
        }

        // 用户令牌兑换账号信息
        HttpAsserts.notBlank(token.getAccessToken(), INTERNAL_SERVER_ERROR, "Dingtalk response is missing accessToken");
        HttpResponse<DingtalkUser> accountResponse = dingtalkRemoteClient.user(token.getAccessToken());
        HttpAsserts.isTrue(accountResponse.isSuccess(), INTERNAL_SERVER_ERROR, "Dingtalk HTTP error: " + accountResponse.getStatus());
        DingtalkUser account = accountResponse.getBody();
        HttpAsserts.notNull(account, INTERNAL_SERVER_ERROR, "Empty Dingtalk response");
        account.checkError();

        // UnionId 兑换当前企业的成员 ID，工作通知不能直接使用 UnionId
        HttpAsserts.notBlank(account.getUnionId(), INTERNAL_SERVER_ERROR, "Dingtalk response is missing unionId");
        HttpResponse<DingtalkResponse<DingtalkUser>> memberIdentityResponse = dingtalkRemoteClient.memberId(appToken,
                Map.of("unionid", account.getUnionId()));
        HttpAsserts.isTrue(memberIdentityResponse.isSuccess(), INTERNAL_SERVER_ERROR, "Dingtalk HTTP error: " + memberIdentityResponse.getStatus());
        DingtalkResponse<DingtalkUser> memberIdentityBody = memberIdentityResponse.getBody();
        HttpAsserts.notNull(memberIdentityBody, INTERNAL_SERVER_ERROR, "Empty Dingtalk response");
        memberIdentityBody.checkError();
        DingtalkUser memberIdentity = memberIdentityBody.getResult();
        HttpAsserts.notNull(memberIdentity, FORBIDDEN, "{admin.auth.enterprise.member.required}");
        HttpAsserts.notBlank(memberIdentity.getUserId(), FORBIDDEN, "{admin.auth.enterprise.member.required}");

        // 查询企业成员详情
        String memberId = memberIdentity.getUserId();
        HttpResponse<DingtalkResponse<DingtalkUser>> userResponse = dingtalkRemoteClient.member(appToken,
                Map.of("userid", memberId));
        HttpAsserts.isTrue(userResponse.isSuccess(), INTERNAL_SERVER_ERROR, "Dingtalk HTTP error: " + userResponse.getStatus());
        DingtalkResponse<DingtalkUser> userBody = userResponse.getBody();
        HttpAsserts.notNull(userBody, INTERNAL_SERVER_ERROR, "Empty Dingtalk response");
        userBody.checkError();
        DingtalkUser user = userBody.getResult();
        HttpAsserts.notNull(user, INTERNAL_SERVER_ERROR, "DingTalk response is missing member details");

        // 补齐已确认的企业和成员标识
        user.setCorpId(corpId);
        user.setUserId(memberId);
        user.setName(StringUtils.defaultIfBlank(user.getName(), memberId));
        return user;
    }
}
