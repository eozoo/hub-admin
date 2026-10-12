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
package com.cowave.hub.admin.infra.auth.dao;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.auth.entity.SysAuthIdentity;
import com.cowave.hub.admin.domain.auth.entity.SysAuthLdap;
import com.cowave.hub.admin.domain.auth.entity.SysAuthPasswd;
import com.cowave.hub.admin.domain.auth.entity.SysAuthProvider;
import com.cowave.hub.admin.domain.auth.enums.ProviderCode;
import com.cowave.hub.admin.domain.auth.enums.ProviderType;
import com.cowave.hub.admin.domain.auth.repository.SysAuthRepository;
import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import com.cowave.hub.admin.infra.auth.mapper.SysAuthIdentityMapper;
import com.cowave.hub.admin.infra.auth.mapper.SysAuthLdapMapper;
import com.cowave.hub.admin.infra.auth.mapper.SysAuthPasswdMapper;
import com.cowave.hub.admin.infra.auth.mapper.SysAuthProviderMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class SysAuthDao extends ServiceImpl<SysAuthIdentityMapper, SysAuthIdentity> implements SysAuthRepository {
    private final SysAuthLdapMapper authLdapMapper;
    private final SysAuthProviderMapper authProviderMapper;
    private final SysAuthPasswdMapper authPasswdMapper;

    @Override
    public SysAuthIdentity queryIdentityById(Long identityId) {
        return getById(identityId);
    }

    @Override
    public SysAuthPasswd queryCurrentPasswd(Integer userId, Date queryTime) {
        return authPasswdMapper.selectOne(new LambdaQueryWrapper<SysAuthPasswd>()
                .eq(SysAuthPasswd::getUserId, userId)
                .eq(SysAuthPasswd::getIsCurrent, 1)
                .le(SysAuthPasswd::getEffectiveTime, queryTime)
                .and(wrapper -> wrapper.isNull(SysAuthPasswd::getExpireTime)
                        .or().gt(SysAuthPasswd::getExpireTime, queryTime))
                .isNull(SysAuthPasswd::getInvalidTime));
    }

    @Override
    public SysAuthLdap queryLdap() {
        return authLdapMapper.selectOne(new LambdaQueryWrapper<SysAuthLdap>()
                .orderByAsc(SysAuthLdap::getLdapId).last("limit 1"));
    }

    @Override
    public SysAuthIdentity queryLdapIdentity(Integer ldapId, String externalSubject) {
        return lambdaQuery()
                .eq(SysAuthIdentity::getLdapId, ldapId)
                .eq(SysAuthIdentity::getExternalSubject, externalSubject)
                .one();
    }

    @Override
    public Page<SysAuthIdentity> queryLdapUsers(Integer ldapId, String userAccount, Page<SysAuthIdentity> page) {
        return lambdaQuery()
                .eq(SysAuthIdentity::getIdentityType, ProviderType.LDAP)
                .eq(SysAuthIdentity::getLdapId, ldapId)
                .like(StringUtils.isNotBlank(userAccount), SysAuthIdentity::getUserAccount, userAccount)
                .page(page);
    }

    @Override
    public SysAuthProvider queryOauthProviderByCode(ProviderCode providerCode) {
        return authProviderMapper.selectOne(new LambdaQueryWrapper<SysAuthProvider>()
                .eq(SysAuthProvider::getProviderCode, providerCode)
                .eq(SysAuthProvider::getProviderType, ProviderType.OAUTH));
    }

    @Override
    public SysAuthProvider queryOauthProviderById(Integer providerId) {
        return authProviderMapper.selectOne(new LambdaQueryWrapper<SysAuthProvider>()
                .eq(SysAuthProvider::getProviderId, providerId)
                .eq(SysAuthProvider::getProviderType, ProviderType.OAUTH));
    }

    @Override
    public SysAuthIdentity queryProviderIdentity(Integer providerId, String externalSubject) {
        return lambdaQuery()
                .eq(SysAuthIdentity::getProviderId, providerId)
                .eq(SysAuthIdentity::getExternalSubject, externalSubject)
                .one();
    }

    @Override
    public Page<SysAuthIdentity> queryProviderUsers(Integer providerId, String userAccount, Page<SysAuthIdentity> page) {
        return lambdaQuery()
                .eq(SysAuthIdentity::getIdentityType, ProviderType.OAUTH)
                .eq(SysAuthIdentity::getProviderId, providerId)
                .like(StringUtils.isNotBlank(userAccount), SysAuthIdentity::getUserAccount, userAccount)
                .page(page);
    }

    @Override
    public List<SysAuthIdentity> queryUserProviderIdentities(Integer userId) {
        return lambdaQuery()
                .eq(SysAuthIdentity::getUserId, userId)
                .isNotNull(SysAuthIdentity::getProviderId)
                .orderByDesc(SysAuthIdentity::getLastSyncTime)
                .orderByDesc(SysAuthIdentity::getId)
                .list();
    }

    @Override
    public SysAuthIdentity queryUserLdapIdentity(Integer ldapId, Integer userId) {
        return lambdaQuery()
                .eq(SysAuthIdentity::getIdentityType, ProviderType.LDAP)
                .eq(SysAuthIdentity::getLdapId, ldapId)
                .eq(SysAuthIdentity::getUserId, userId)
                .orderByDesc(SysAuthIdentity::getLastSyncTime)
                .orderByDesc(SysAuthIdentity::getId)
                .last("limit 1")
                .one();
    }

    @Override
    public List<SysAuthProvider> queryOauthProviders() {
        return authProviderMapper.selectList(new LambdaQueryWrapper<SysAuthProvider>()
                .eq(SysAuthProvider::getProviderType, ProviderType.OAUTH)
                .orderByAsc(SysAuthProvider::getProviderSort));
    }

    @Override
    public List<SysAuthProvider> queryEnabledOauthProviders() {
        return authProviderMapper.selectList(new LambdaQueryWrapper<SysAuthProvider>()
                .eq(SysAuthProvider::getProviderType, ProviderType.OAUTH)
                .eq(SysAuthProvider::getStatus, EnableStatus.ENABLE)
                .orderByAsc(SysAuthProvider::getProviderSort));
    }

    @Override
    public List<SysAuthIdentity> queryProviderIdentities(Integer providerId, List<Integer> userIds) {
        return userIds.isEmpty() ? List.of() : lambdaQuery().eq(SysAuthIdentity::getProviderId, providerId)
                .eq(SysAuthIdentity::getIdentityType, ProviderType.OAUTH)
                .eq(SysAuthIdentity::getAuthStatus, EnableStatus.ENABLE)
                .in(SysAuthIdentity::getUserId, userIds).list();
    }

    @Override
    public void createPasswd(SysAuthPasswd passwd) {
        authPasswdMapper.insert(passwd);
    }

    @Override
    public int invalidateCurrentPasswd(SysAuthPasswd passwd) {
        return authPasswdMapper.update(null, new LambdaUpdateWrapper<SysAuthPasswd>()
                .eq(SysAuthPasswd::getUserId, passwd.getUserId())
                .eq(SysAuthPasswd::getIsCurrent, 1)
                .set(SysAuthPasswd::getIsCurrent, 0)
                .set(SysAuthPasswd::getInvalidTime, passwd.getEffectiveTime())
                .set(SysAuthPasswd::getUpdateBy, passwd.getCreateBy())
                .set(SysAuthPasswd::getUpdateTime, passwd.getCreateTime()));
    }

    @Override
    public void createLdap(SysAuthLdap config) {
        authLdapMapper.insert(config);
    }

    @Override
    public void updateLdap(SysAuthLdap config) {
        authLdapMapper.updateById(config);
    }

    @Override
    public void updateLdapIdentityStatus(SysAuthIdentity identity) {
        lambdaUpdate()
                .eq(SysAuthIdentity::getId, identity.getId())
                .eq(SysAuthIdentity::getLdapId, identity.getLdapId())
                .eq(SysAuthIdentity::getIdentityType, ProviderType.LDAP)
                .set(SysAuthIdentity::getAuthStatus, identity.getAuthStatus())
                .set(SysAuthIdentity::getUpdateTime, identity.getUpdateTime())
                .update();
    }

    @Override
    public void deleteLdapIdentity(Integer ldapId, Long identityId) {
        lambdaUpdate()
                .eq(SysAuthIdentity::getId, identityId)
                .eq(SysAuthIdentity::getLdapId, ldapId)
                .eq(SysAuthIdentity::getIdentityType, ProviderType.LDAP)
                .remove();
    }

    @Override
    public void createOauthProvider(SysAuthProvider provider) {
        authProviderMapper.insert(provider);
    }

    @Override
    public void updateOauthProvider(SysAuthProvider provider) {
        authProviderMapper.update(null, new LambdaUpdateWrapper<SysAuthProvider>()
                .eq(SysAuthProvider::getProviderId, provider.getProviderId())
                .set(SysAuthProvider::getClientId, provider.getClientId())
                .set(SysAuthProvider::getClientSecret, provider.getClientSecret())
                .set(SysAuthProvider::getAuthUrl, provider.getAuthUrl())
                .set(SysAuthProvider::getRedirectUrl, provider.getRedirectUrl())
                .set(SysAuthProvider::getAuthScope, provider.getAuthScope())
                .set(SysAuthProvider::getCorpId, provider.getCorpId())
                .set(SysAuthProvider::getAgentId, provider.getAgentId())
                .set(SysAuthProvider::getStatus, provider.getStatus())
                .set(SysAuthProvider::getUpdateBy, provider.getUpdateBy())
                .set(SysAuthProvider::getUpdateTime, provider.getUpdateTime()));
    }

    @Override
    public void updateProviderIdentityStatus(SysAuthIdentity identity) {
        lambdaUpdate()
                .eq(SysAuthIdentity::getId, identity.getId())
                .eq(SysAuthIdentity::getProviderId, identity.getProviderId())
                .eq(SysAuthIdentity::getIdentityType, ProviderType.OAUTH)
                .set(SysAuthIdentity::getAuthStatus, identity.getAuthStatus())
                .set(SysAuthIdentity::getUpdateTime, identity.getUpdateTime())
                .update();
    }

    @Override
    public void deleteProviderIdentity(Integer providerId, Long identityId) {
        lambdaUpdate()
                .eq(SysAuthIdentity::getId, identityId)
                .eq(SysAuthIdentity::getProviderId, providerId)
                .eq(SysAuthIdentity::getIdentityType, ProviderType.OAUTH)
                .remove();
    }
}
