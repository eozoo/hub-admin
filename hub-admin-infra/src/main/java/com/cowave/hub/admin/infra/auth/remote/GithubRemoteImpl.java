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
import com.cowave.hub.admin.domain.auth.entity.bo.GithubToken;
import com.cowave.hub.admin.domain.auth.entity.bo.GithubUser;
import com.cowave.hub.admin.domain.auth.remote.GithubRemote;
import com.cowave.hub.admin.infra.auth.remote.client.GithubRemoteClient;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.http.client.response.HttpResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import static com.cowave.zoo.http.client.constants.HttpCode.INTERNAL_SERVER_ERROR;

/**
 * @author shanhuiming
 */
@RequiredArgsConstructor
@Component
public class GithubRemoteImpl implements GithubRemote {
    private final GithubRemoteClient githubRemoteClient;

    @Override
    public GithubUser getUser(SysAuthProvider provider, String code) {
        // 授权码兑换令牌
        HttpResponse<GithubToken> tokenResponse = githubRemoteClient.getToken(
                provider.getClientId(), provider.getClientSecret(), provider.getRedirectUrl(), code);
        HttpAsserts.isTrue(tokenResponse.isSuccess(), INTERNAL_SERVER_ERROR, tokenResponse.getMessage());
        // 令牌兑换用户信息
        GithubToken token = tokenResponse.getBody();
        HttpAsserts.notNull(token, INTERNAL_SERVER_ERROR, "{admin.auth.oauth.token.empty}", "GitHub");
        HttpAsserts.notBlank(token.getAccessToken(), INTERNAL_SERVER_ERROR, "{admin.auth.oauth.accessToken.empty}", "GitHub");
        HttpResponse<GithubUser> userResponse = githubRemoteClient.getUser(token.getAccessToken());
        HttpAsserts.isTrue(userResponse.isSuccess(), INTERNAL_SERVER_ERROR, userResponse.getMessage());
        return userResponse.getBody();
    }
}
