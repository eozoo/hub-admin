package com.cowave.hub.admin.domain.auth.biz.impl;

import com.cowave.hub.admin.domain.auth.biz.SysAuthBiz;
import com.cowave.hub.admin.domain.auth.entity.SysAuthIdentity;
import com.cowave.hub.admin.domain.auth.entity.SysAuthLdap;
import com.cowave.hub.admin.domain.auth.entity.SysAuthPasswd;
import com.cowave.hub.admin.domain.auth.entity.SysAuthProvider;
import com.cowave.hub.admin.domain.auth.repository.SysAuthRepository;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@RequiredArgsConstructor
@Component
public class SysAuthBizImpl implements SysAuthBiz {

    private final SysAuthRepository authRepository;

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
