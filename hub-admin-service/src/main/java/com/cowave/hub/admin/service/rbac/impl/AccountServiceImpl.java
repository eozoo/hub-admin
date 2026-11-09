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
package com.cowave.hub.admin.service.rbac.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.auth.biz.AuthBiz;
import com.cowave.hub.admin.domain.auth.biz.UserTokenBiz;
import com.cowave.hub.admin.domain.auth.entity.SysAuthPasswd;
import com.cowave.hub.admin.domain.auth.enums.PasswdAlgo;
import com.cowave.hub.admin.domain.auth.enums.PasswdSource;
import com.cowave.hub.admin.domain.rbac.biz.TenantBiz;
import com.cowave.hub.admin.domain.rbac.biz.UserBiz;
import com.cowave.hub.admin.domain.rbac.entity.SysTenantUser;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.entity.command.AccountCreate;
import com.cowave.hub.admin.domain.rbac.entity.command.AccountPasswdUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.AccountStatusUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.AccountUpdate;
import com.cowave.hub.admin.domain.rbac.entity.query.AccountQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.AccountExportVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.AccountImportVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.AccountVo;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac.repository.facade.UserRepositoryFacade;
import com.cowave.hub.admin.domain.sys.repository.facade.ConfigRepositoryFacade;
import com.cowave.hub.admin.service.rbac.AccountService;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.framework.access.operation.OperationContext;
import com.cowave.zoo.framework.access.security.BearerTokenService;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.http.client.asserts.HttpHintException;
import com.cowave.zoo.tools.Collections;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Set;

import static com.cowave.zoo.http.client.constants.HttpCode.*;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {
    private final UserTokenBiz tokenPermissionBiz;
    private final UserBiz userBiz;
    private final TenantBiz tenantBiz;
    private final AuthBiz authBiz;
    private final UserRepositoryFacade userRepositoryFacade;
    private final ConfigRepositoryFacade configRepositoryFacade;
    private final PasswordEncoder passwordEncoder;
    private final BearerTokenService bearerTokenService;
    private final Validator validator;

    @Override
    public Page<AccountVo> list(AccountQuery query, long pageIndex, long pageSize) {
        systemOnly();
        Page<SysUser> accounts = userRepositoryFacade.queryAccountList(query, pageIndex, pageSize);
        Page<AccountVo> page = new Page<>(accounts.getCurrent(), accounts.getSize(), accounts.getTotal());
        page.setRecords(Collections.copyToList(accounts.getRecords(), AccountVo::fromUser));
        return page;
    }

    @Override
    public AccountVo info(Integer userId) {
        systemOnly();
        SysUser user = userRepositoryFacade.queryAccountById(userId);
        return user == null ? null : AccountVo.fromUser(user);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void create(AccountCreate accountCreate) {
        systemOnly();
        validPassword(accountCreate.getUserPasswd());
        createAccount(accountCreate);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(AccountUpdate accountUpdate) {
        systemOnly();
        SysUser preUser = userRepositoryFacade.queryAccountById(accountUpdate.getUserId());
        if (preUser == null) {
            return;
        }
        SysUser user = accountUpdate.newUser();
        user.setUserAccount(preUser.getUserAccount());
        OperationContext.prepareContent(AccountVo.fromUser(preUser));
        user.setUpdateBy(Access.userAccount());
        user.setUpdateTime(Access.accessTime());
        userBiz.updateAccount(user);
        if (preUser.getUserType() != user.getUserType()) {
            revokeAfterCommit(List.of(preUser.getUserAccount()));
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateStatus(AccountStatusUpdate statusUpdate) {
        systemOnly();
        SysUser preUser = userRepositoryFacade.queryAccountById(statusUpdate.getUserId());
        if (preUser == null) {
            return;
        }
        SysUser user = new SysUser();
        user.setUserId(statusUpdate.getUserId());
        user.setUserAccount(preUser.getUserAccount());
        user.setUserStatus(statusUpdate.getUserStatus());
        user.setUpdateBy(Access.userAccount());
        user.setUpdateTime(Access.accessTime());
        OperationContext.prepareContent(AccountVo.fromUser(preUser));
        userBiz.updateAccountStatus(user);
        tokenPermissionBiz.markAffectedTokens(null, List.of(user.getUserId()));
        if (statusUpdate.getUserStatus() == EnableStatus.DISABLE) {
            revokeAfterCommit(List.of(preUser.getUserAccount()));
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updatePasswd(AccountPasswdUpdate passwdUpdate) {
        systemOnly();
        validPassword(passwdUpdate.getUserPasswd());
        SysUser user = userRepositoryFacade.queryAccountById(passwdUpdate.getUserId());
        if (user == null) {
            return;
        }
        HttpAsserts.isFalse("sysAdmin".equals(user.getUserAccount()), BAD_REQUEST, "{admin.user.protected}");
        SysAuthPasswd passwd = new SysAuthPasswd();
        passwd.setUserId(user.getUserId());
        passwd.setPasswdHash(passwordEncoder.encode(passwdUpdate.getUserPasswd()));
        passwd.setPasswdAlgo(PasswdAlgo.BCRYPT);
        passwd.setEffectiveTime(Access.accessTime());
        passwd.setNeedChange(1);
        passwd.setChangeSource(PasswdSource.ADMIN);
        passwd.setCreateBy(Access.userAccount());
        passwd.setCreateTime(Access.accessTime());
        authBiz.resetPasswd(passwd);
        revokeAfterCommit(List.of(user.getUserAccount()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Integer> userIds) {
        systemOnly();
        List<SysUser> users = userRepositoryFacade.queryAccountsByIds(userIds);
        OperationContext.prepareContent(Collections.copyToList(users, AccountVo::fromUser));
        userBiz.deleteAccount(users, Access.userAccount(), Access.accessTime());
        tenantBiz.removeAccountMembers(Collections.copyToList(users, SysUser::getUserId), Access.userAccount(), Access.accessTime());
        if (!users.isEmpty()) {
            tokenPermissionBiz.markAffectedTokens(null, Collections.copyToList(users, SysUser::getUserId));
        }
        revokeAfterCommit(Collections.copyToList(users, SysUser::getUserAccount));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void importAccounts(List<AccountImportVo> accounts, boolean updateSupport) {
        systemOnly();
        String password = configRepositoryFacade.queryConfigValue(1, "hub.initPassword");
        HttpAsserts.notBlank(password, BAD_REQUEST, "{admin.user.passwd.null}");
        validPassword(password);
        for (int index = 0; index < accounts.size(); index++) {
            AccountCreate create = accounts.get(index).newUser(password);
            Set<jakarta.validation.ConstraintViolation<AccountCreate>> errors = validator.validate(create);
            if (!errors.isEmpty()) {
                throw new HttpHintException(BAD_REQUEST, "{admin.user.import.invalid}", index + 2, errors.iterator().next().getMessage());
            }
            SysUser preUser = userRepositoryFacade.queryByAccount(create.getUserAccount().trim());
            if (preUser == null) {
                createAccount(create);
            } else {
                HttpAsserts.isTrue(updateSupport, BAD_REQUEST, "{admin.user.account.conflict}", create.getUserAccount());
                // 覆盖导入只更新资料，不重置密码、账号类型或既有租户授权。
                SysUser user = create.newUser();
                user.setUserId(preUser.getUserId());
                user.setUserType(preUser.getUserType());
                user.setUserNick(preUser.getUserNick());
                user.setUpdateBy(Access.userAccount());
                user.setUpdateTime(Access.accessTime());
                userBiz.updateAccount(user);
            }
        }
    }

    @Override
    public List<AccountExportVo> export(AccountQuery query) {
        systemOnly();
        return Collections.copyToList(userRepositoryFacade.queryAccountList(query), AccountExportVo::fromUser);
    }

    private void systemOnly() {
        Integer tenantId = Access.tenantId();
        HttpAsserts.equals(1, tenantId, FORBIDDEN, "{admin.user.global.only}");
    }

    private void validPassword(String password) {
        HttpAsserts.isTrue(password.getBytes(StandardCharsets.UTF_8).length <= 72, BAD_REQUEST, "{admin.user.passwd.length}");
    }

    private void createAccount(AccountCreate accountCreate) {
        String operator = Access.userAccount();
        Date time = Access.accessTime();
        SysUser user = accountCreate.newUser();
        user.setUserStatus(EnableStatus.ENABLE);
        user.setCreateBy(operator);
        user.setCreateTime(time);
        userBiz.createAccount(user);
        SysAuthPasswd passwd = new SysAuthPasswd();
        passwd.setUserId(user.getUserId());
        passwd.setPasswdHash(passwordEncoder.encode(accountCreate.getUserPasswd()));
        passwd.setPasswdAlgo(PasswdAlgo.BCRYPT);
        passwd.setNeedChange(1);
        passwd.setEffectiveTime(time);
        passwd.setChangeSource(PasswdSource.INITIAL);
        passwd.setCreateBy(operator);
        passwd.setCreateTime(time);
        authBiz.createPasswd(passwd);
        // 系统租户为新账号的默认租户，同时补齐所有账号必须拥有的公共访客关系。
        SysTenantUser member = new SysTenantUser();
        member.setTenantId(1);
        member.setUserId(user.getUserId());
        member.setUserCode("u-" + user.getUserId());
        member.setIsDefault(1);
        member.setJoinTime(time);
        member.setCreateBy(operator);
        member.setCreateTime(time);
        tenantBiz.createMember(member);
        tenantBiz.grantPublicVisitor(user, operator, time);
    }

    private void revokeAfterCommit(List<String> accounts) {
        if (accounts.isEmpty()) {
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                for (String account : accounts) {
                    try {
                        bearerTokenService.revokeUserTokens(account);
                    } catch (Exception exception) {
                        log.warn("Failed to revoke account sessions, account={}", account, exception);
                    }
                }
            }
        });
    }
}
