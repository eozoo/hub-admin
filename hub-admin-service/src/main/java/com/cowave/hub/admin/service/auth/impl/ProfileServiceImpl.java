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
package com.cowave.hub.admin.service.auth.impl;

import com.cowave.hub.admin.domain.sys.enums.OpModule;
import com.cowave.hub.admin.domain.sys.enums.AttachType;
import com.cowave.hub.admin.domain.auth.biz.SysAuthBiz;
import com.cowave.hub.admin.domain.auth.entity.SysAuthIdentity;
import com.cowave.hub.admin.domain.auth.entity.SysAuthLdap;
import com.cowave.hub.admin.domain.auth.entity.SysAuthPasswd;
import com.cowave.hub.admin.domain.auth.entity.SysAuthProvider;
import com.cowave.hub.admin.domain.auth.entity.command.MfaBind;
import com.cowave.hub.admin.domain.auth.entity.command.MfaDisable;
import com.cowave.hub.admin.domain.auth.entity.command.PasswdReset;
import com.cowave.hub.admin.domain.auth.entity.command.ProfileUpdate;
import com.cowave.hub.admin.domain.auth.entity.vo.IdentityBindingVo;
import com.cowave.hub.admin.domain.auth.entity.vo.MfaVo;
import com.cowave.hub.admin.domain.auth.entity.vo.UserProfileVo;
import com.cowave.hub.admin.domain.auth.enums.PasswdAlgo;
import com.cowave.hub.admin.domain.auth.enums.PasswdSource;
import com.cowave.hub.admin.domain.auth.enums.ProviderCode;
import com.cowave.hub.admin.domain.auth.repository.facade.SysAuthRepositoryFacade;
import com.cowave.hub.admin.domain.rbac2.biz.SysUserBiz;
import com.cowave.hub.admin.domain.rbac2.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac2.entity.SysUser;
import com.cowave.hub.admin.domain.rbac2.entity.pto.UserDeptPto;
import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysDeptRepositoryFacade;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysPostRepositoryFacade;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysRoleRepositoryFacade;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysTenantRepositoryFacade;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysUserRepositoryFacade;
import com.cowave.hub.admin.domain.sys.biz.SysAttachBiz;
import com.cowave.hub.admin.service.auth.ProfileService;
import com.cowave.hub.admin.service.auth.support.MfaAuthVerifier;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.framework.access.security.AccessUserDetails;
import com.cowave.zoo.framework.access.security.BearerTokenService;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@RequiredArgsConstructor
@Service
public class ProfileServiceImpl implements ProfileService {
    private final PasswordEncoder passwordEncoder;
    private final BearerTokenService bearerTokenService;
    private final SysAttachBiz attachBiz;
    private final SysUserBiz userBiz;
    private final SysAuthBiz authBiz;
    private final SysAuthRepositoryFacade authRepositoryFacade;
    private final SysRoleRepositoryFacade roleRepositoryFacade;
    private final SysPostRepositoryFacade postRepositoryFacade;
    private final SysDeptRepositoryFacade deptRepositoryFacade;
    private final SysUserRepositoryFacade userRepositoryFacade;
    private final SysTenantRepositoryFacade tenantRepositoryFacade;

    @Override
    public UserProfileVo info() throws Exception {
        AccessUserDetails userDetails = Access.userDetails();
        // 用户信息
        Integer userId = userDetails.getUserId();
        SysUser user = userRepositoryFacade.queryById(userId);
        HttpAsserts.notNull(user, BAD_REQUEST, "{admin.user.not.exist}");
        // 租户信息
        Integer tenantId = userDetails.getTenantId();
        SysTenant tenant = tenantRepositoryFacade.queryById(tenantId);
        HttpAsserts.notNull(tenant, BAD_REQUEST, "{admin.tenant.not.exist}");
        // 角色
        List<String> roles = roleRepositoryFacade.queryRoleNames(tenantId, userId);
        // 部门岗位
        List<UserDeptPto> userDepts = deptRepositoryFacade.queryUserDepts(tenantId, userId);
        List<Integer> postIds = userDepts.stream().map(UserDeptPto::getPostId).filter(Objects::nonNull).distinct().toList();
        Map<Integer, String> postNames = new HashMap<>();
        if (!postIds.isEmpty()) {
            postRepositoryFacade.queryByIds(tenantId, postIds).forEach(post -> postNames.put(post.getPostId(), post.getPostName()));
        }
        List<String> depts = userDepts.stream().map(dept -> {
            String postName = postNames.get(dept.getPostId());
            return postName == null ? dept.getDeptName() : dept.getDeptName() + "/" + postName;
        }).distinct().sorted().toList();
        // 汇报人
        List<String> parents = userRepositoryFacade.queryParentNames(tenantId, userId);
        UserProfileVo profile = new UserProfileVo();
        profile.setTenantId(tenantId);
        profile.setTenantName(tenant.getTenantName());
        profile.setUserId(userId);
        profile.setUserCode(Access.userCode());
        profile.setUserType(userDetails.getUserType());
        profile.setUserName(user.getUserName());
        profile.setUserAccount(user.getUserAccount());
        profile.setUserSex(user.getUserSex());
        profile.setUserPhone(user.getUserPhone());
        profile.setUserEmail(user.getUserEmail());
        profile.setCreateTime(user.getCreateTime());
        profile.setRoles(roles);
        profile.setDepts(depts);
        profile.setParents(parents);
        profile.setAvatar(user.getUserAvatar());
        return profile;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ProfileUpdate profile) throws Exception {
        Integer userId = Access.userId();
        SysUser user = userRepositoryFacade.queryById(userId);
        HttpAsserts.notNull(user, BAD_REQUEST, "{admin.user.not.exist}");
        user.setUserName(profile.getUserName());
        user.setUserSex(profile.getUserSex() == null ? null : profile.getUserSex().getVal());
        user.setUserPhone(profile.getUserPhone());
        user.setUserEmail(profile.getUserEmail());
        user.setUpdateBy(Access.userAccount());
        user.setUpdateTime(Access.accessTime());
        userBiz.updateProfile(user);
        attachBiz.reserveByOwner(user.getUserAccount(), OpModule.SYSTEM_USER, AttachType.AVATAR, 3, Access.userAccount(), Access.accessTime());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void resetPasswd(PasswdReset passwdReset) {
        int passwdBytes = passwdReset.getNewPasswd().getBytes(StandardCharsets.UTF_8).length;
        HttpAsserts.isTrue(passwdBytes <= 72, BAD_REQUEST, "{admin.user.passwd.length}");

        SysAuthPasswd prePasswd = authRepositoryFacade.queryCurrentPasswd(Access.userId(), Access.accessTime());
        HttpAsserts.notNull(prePasswd, BAD_REQUEST, "{admin.user.not.exist}");
        String passwdHash = prePasswd.getPasswdHash();
        boolean oldPasswdMatches = passwordEncoder.matches(passwdReset.getOldPasswd(), passwdHash);
        HttpAsserts.isTrue(oldPasswdMatches, BAD_REQUEST, "{admin.user.passwd.failed}");
        boolean newPasswdMatches = passwordEncoder.matches(passwdReset.getNewPasswd(), passwdHash);
        HttpAsserts.isFalse(newPasswdMatches, BAD_REQUEST, "{admin.user.passwd.repeat}");
        SysAuthPasswd newPasswd = new SysAuthPasswd();
        newPasswd.setUserId(Access.userId());
        newPasswd.setPasswdHash(passwordEncoder.encode(passwdReset.getNewPasswd()));
        newPasswd.setPasswdAlgo(PasswdAlgo.BCRYPT);
        newPasswd.setEffectiveTime(Access.accessTime());
        newPasswd.setChangeSource(PasswdSource.SELF);
        newPasswd.setCreateBy(Access.userAccount());
        newPasswd.setCreateTime(Access.accessTime());
        authBiz.changePasswd(newPasswd);
        // 撤销全部授权
        bearerTokenService.revokeUserTokens(Access.userAccount());
    }

    @Override
    public MfaVo generateMfa() {
        MfaVo mfaVo = new MfaVo();
        SysUser sysUser = userRepositoryFacade.queryById(Access.userId());
        HttpAsserts.notNull(sysUser, BAD_REQUEST, "{admin.user.not.exist}");
        String mfaKey = sysUser.getMfa();
        mfaVo.setEnabled(StringUtils.isNotBlank(mfaKey));
        if (!mfaVo.isEnabled()) {
            mfaKey = MfaAuthVerifier.generateKey();
            String mfaUrl = MfaAuthVerifier.generateAuthUrl(Access.userAccount(), mfaKey);
            mfaVo.setMfaUrl(mfaUrl);
            mfaVo.setMfaKey(mfaKey);
        }
        return mfaVo;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void enableMfa(MfaBind mfaBind) {
        SysUser user = userRepositoryFacade.queryById(Access.userId());
        HttpAsserts.notNull(user, BAD_REQUEST, "{admin.user.not.exist}");
        HttpAsserts.isBlank(user.getMfa(), BAD_REQUEST, "{admin.mfa.code.invalid}");

        boolean mfaCodeValid = MfaAuthVerifier.validateCode(mfaBind.getMfaKey(), mfaBind.getMfaCode());
        HttpAsserts.isTrue(mfaCodeValid, BAD_REQUEST, "{admin.mfa.code.invalid}");
        user.setMfa(mfaBind.getMfaKey());
        user.setUpdateBy(Access.userAccount());
        user.setUpdateTime(Access.accessTime());
        userBiz.updateMfa(user);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void disableMfa(MfaDisable mfaDisable) {
        SysUser user = userRepositoryFacade.queryById(Access.userId());
        HttpAsserts.notNull(user, BAD_REQUEST, "{admin.user.not.exist}");
        HttpAsserts.notBlank(user.getMfa(), BAD_REQUEST, "{admin.mfa.code.invalid}");

        boolean mfaCodeValid = MfaAuthVerifier.validateCode(user.getMfa(), mfaDisable.getMfaCode());
        HttpAsserts.isTrue(mfaCodeValid, BAD_REQUEST, "{admin.mfa.code.invalid}");
        user.setMfa(null);
        user.setUpdateBy(Access.userAccount());
        user.setUpdateTime(Access.accessTime());
        userBiz.updateMfa(user);
    }

    @Override
    public List<IdentityBindingVo> identities() {
        // OAuth身份
        Map<Integer, SysAuthIdentity> oauthIdentities = new HashMap<>();
        for (SysAuthIdentity identity : authRepositoryFacade.queryUserProviderIdentities(Access.userId())) {
            oauthIdentities.putIfAbsent(identity.getProviderId(), identity);
        }
        // Ldap身份
        SysAuthLdap ldap = authRepositoryFacade.queryLdap();
        SysAuthIdentity ldapIdentity = null;
        if(ldap != null) {
            ldapIdentity = authRepositoryFacade.queryUserLdapIdentity(ldap.getLdapId(), Access.userId());
        }
        // OAuth认证方
        List<SysAuthProvider> providerList = authRepositoryFacade.queryOauthProviders();
        List<IdentityBindingVo> voList = new ArrayList<>();
        voList.add(IdentityBindingVo.from(ProviderCode.LDAP,
                ldap == null ? EnableStatus.DISABLE : ldap.getLdapStatus(), ldapIdentity));
        voList.addAll(Collections.copyToList(providerList, provider -> IdentityBindingVo.from(
                provider.getProviderCode(), provider.getStatus(), oauthIdentities.get(provider.getProviderId()))));
        return voList;
    }
}
