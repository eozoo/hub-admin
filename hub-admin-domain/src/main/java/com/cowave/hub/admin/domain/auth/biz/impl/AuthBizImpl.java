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
package com.cowave.hub.admin.domain.auth.biz.impl;

import com.cowave.hub.admin.domain.auth.biz.AuthBiz;
import com.cowave.hub.admin.domain.auth.entity.SysAuthIdentity;
import com.cowave.hub.admin.domain.auth.entity.SysAuthLdap;
import com.cowave.hub.admin.domain.auth.entity.SysAuthPasswd;
import com.cowave.hub.admin.domain.auth.entity.SysAuthProvider;
import com.cowave.hub.admin.domain.auth.repository.AuthRepository;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@RequiredArgsConstructor
@Component
public class AuthBizImpl implements AuthBiz {
    private final AuthRepository authRepository;

    @Override
    public void createPasswd(SysAuthPasswd passwd) {
        authRepository.createPasswd(passwd);
    }

    @Override
    public void changePasswd(SysAuthPasswd passwd) {
        int invalidatedPasswords = authRepository.invalidateCurrentPasswd(passwd);
        HttpAsserts.equals(invalidatedPasswords, 1, BAD_REQUEST, "{admin.user.not.exist}");
        authRepository.createPasswd(passwd);
    }

    @Override
    public void resetPasswd(SysAuthPasswd passwd) {
        // 不受原密码生效或到期时间影响；外部账号没有本地密码时也可直接建立
        authRepository.invalidateCurrentPasswd(passwd);
        authRepository.createPasswd(passwd);
    }

    @Override
    public void createIdentity(SysAuthIdentity identity) {
        authRepository.save(identity);
    }

    @Override
    public void updateIdentity(SysAuthIdentity identity) {
        authRepository.updateById(identity);
    }

    @Override
    public void saveLdap(SysAuthLdap config) {
        if (config.getLdapId() == null) {
            authRepository.createLdap(config);
        } else {
            authRepository.updateLdap(config);
        }
    }

    @Override
    public void updateLdapIdentityStatus(SysAuthIdentity identity) {
        authRepository.updateLdapIdentityStatus(identity);
    }

    @Override
    public void deleteLdapIdentity(Integer ldapId, Long identityId) {
        authRepository.deleteLdapIdentity(ldapId, identityId);
    }

    @Override
    public void saveOauthProvider(SysAuthProvider provider) {
        if (provider.getProviderId() == null) {
            authRepository.createOauthProvider(provider);
        } else {
            authRepository.updateOauthProvider(provider);
        }
    }

    @Override
    public void updateProviderIdentityStatus(SysAuthIdentity identity) {
        authRepository.updateProviderIdentityStatus(identity);
    }

    @Override
    public void deleteProviderIdentity(Integer providerId, Long identityId) {
        authRepository.deleteProviderIdentity(providerId, identityId);
    }
}
