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

import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.auth.biz.SysAuthBiz;
import com.cowave.hub.admin.domain.auth.entity.SysAuthPasswd;
import com.cowave.hub.admin.domain.auth.enums.PasswdAlgo;
import com.cowave.hub.admin.domain.auth.enums.PasswdSource;
import com.cowave.hub.admin.domain.rbac2.biz.SysTenantBiz;
import com.cowave.hub.admin.domain.rbac2.biz.SysUserBiz;
import com.cowave.hub.admin.domain.rbac2.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac2.entity.SysUser;
import com.cowave.hub.admin.domain.rbac2.entity.command.*;
import com.cowave.hub.admin.domain.rbac2.entity.query.TenantQuery;
import com.cowave.hub.admin.domain.rbac2.entity.vo.TenantManagerVo;
import com.cowave.hub.admin.domain.rbac2.entity.vo.TenantOptionsVo;
import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysTenantRepositoryFacade;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysUserRepositoryFacade;
import com.cowave.hub.admin.service.rbac.SysTenantService;
import com.cowave.zoo.framework.access.Access;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class SysTenantServiceImpl implements SysTenantService {
    private final SysTenantBiz tenantBiz;
    private final SysTenantRepositoryFacade tenantRepositoryFacade;
    private final SysUserBiz userBiz;
    private final SysUserRepositoryFacade userRepositoryFacade;
    private final SysAuthBiz authBiz;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<TenantOptionsVo> queryTenantOptions() {
        return tenantRepositoryFacade.queryList().stream().map(TenantOptionsVo::fromTenant).toList();
    }

    @Override
    public Page<SysTenant> list(TenantQuery query, long pageIndex, long pageSize) {
        return tenantRepositoryFacade.queryPage(query, pageIndex, pageSize);
    }

    @Override
    public SysTenant info(Integer tenantId) {
        return tenantRepositoryFacade.queryById(tenantId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void create(TenantCreate tenantCreate) {
        SysTenant tenant = tenantCreate.newTenant();
        tenant.setStatus(EnableStatus.ENABLE);
        tenant.setUserCount(0);
        tenant.setIsDelete(0);
        tenant.setViewIndex("index_tenant");
        tenant.setCreateBy(Access.userAccount());
        tenant.setCreateTime(Access.accessTime());
        tenantBiz.create(tenant);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(TenantUpdate tenantUpdate) {
        SysTenant tenant = tenantUpdate.newTenant();
        tenant.setUpdateBy(Access.userAccount());
        tenant.setUpdateTime(Access.accessTime());
        tenantBiz.update(tenant);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateStatus(TenantStatusUpdate statusUpdate) {
        SysTenant tenant = tenantRepositoryFacade.queryById(statusUpdate.getTenantId());
        HttpAsserts.notNull(tenant, BAD_REQUEST, "{admin.tenant.not.exist}");
        tenant.setUpdateBy(Access.userAccount());
        tenant.setUpdateTime(Access.accessTime());
        tenantBiz.updateStatus(tenant, statusUpdate.getStatus());
    }

    @Override
    public Page<TenantManagerVo> listManager(Integer tenantId, long pageIndex, long pageSize) {
        SysTenant tenant = tenantRepositoryFacade.queryById(tenantId);
        HttpAsserts.notNull(tenant, BAD_REQUEST, "{admin.tenant.not.exist}");
        return tenantRepositoryFacade.queryManagers(tenantId, pageIndex, pageSize);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void grantManager(TenantManagerGrant managerGrant) {
        SysTenant tenant = tenantRepositoryFacade.queryById(managerGrant.getTenantId());
        HttpAsserts.notNull(tenant, BAD_REQUEST, "{admin.tenant.not.exist}");
        SysUser user = userRepositoryFacade.queryById(managerGrant.getUserId());
        HttpAsserts.notNull(user, BAD_REQUEST, "{admin.user.not.exist}");
        tenantBiz.grantTenantManager(tenant, user, Access.userAccount(), Access.accessTime());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void createManager(TenantManagerCreate managerCreate) {
        int passwdBytes = managerCreate.getUserPasswd().getBytes(StandardCharsets.UTF_8).length;
        HttpAsserts.isTrue(passwdBytes <= 72, BAD_REQUEST, "{admin.user.passwd.length}");
        SysTenant tenant = tenantRepositoryFacade.queryById(managerCreate.getTenantId());
        HttpAsserts.notNull(tenant, BAD_REQUEST, "{admin.tenant.not.exist}");
        // 创建账号
        SysUser user = managerCreate.newUser();
        user.setUserStatus(EnableStatus.ENABLE);
        user.setIsDelete(0);
        user.setCreateBy(Access.userAccount());
        user.setCreateTime(Access.accessTime());
        userBiz.createUser(user);
        // 创建密码
        SysAuthPasswd passwd = new SysAuthPasswd();
        passwd.setUserId(user.getUserId());
        passwd.setPasswdHash(passwordEncoder.encode(managerCreate.getUserPasswd()));
        passwd.setPasswdAlgo(PasswdAlgo.BCRYPT);
        passwd.setIsCurrent(1);
        passwd.setNeedChange(1);
        passwd.setEffectiveTime(Access.accessTime());
        passwd.setChangeSource(PasswdSource.INITIAL);
        passwd.setCreateBy(Access.userAccount());
        passwd.setCreateTime(Access.accessTime());
        authBiz.createPasswd(passwd);
        // 授予租户管理员
        tenantBiz.grantTenantManager(tenant, user, Access.userAccount(), Access.accessTime());
        // 同时作为访客加入公共租户
        tenantBiz.grantPublicVisitor(user, Access.userAccount(), Access.accessTime());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void removeManager(TenantManagerRemove managerRemove) {
        SysTenant tenant = tenantRepositoryFacade.queryById(managerRemove.getTenantId());
        HttpAsserts.notNull(tenant, BAD_REQUEST, "{admin.tenant.not.exist}");
        tenantBiz.removeManagers(tenant, managerRemove.getUserIds());
    }

    @Override
    public List<TenantManagerVo> managerCandidates(String keyword) {
        return userRepositoryFacade.queryManagerCandidates(keyword);
    }
}
