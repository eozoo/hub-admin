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

import com.cowave.hub.admin.domain.sys.enums.OpModule;
import com.cowave.hub.admin.domain.sys.enums.AttachType;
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
import com.cowave.hub.admin.domain.rbac2.entity.vo.TenantInfoVo;
import com.cowave.hub.admin.domain.rbac2.entity.vo.TenantOptionsVo;
import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysTenantRepositoryFacade;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysUserRepositoryFacade;
import com.cowave.hub.admin.domain.sys.biz.SysAttachBiz;
import com.cowave.hub.admin.domain.sys.biz.SysConfigBiz;
import com.cowave.hub.admin.domain.sys.entity.pto.AttachPto;
import com.cowave.hub.admin.domain.sys.entity.SysAttachOwner;
import com.cowave.hub.admin.domain.sys.repository.facade.SysAttachRepositoryFacade;
import com.cowave.hub.admin.service.rbac.SysTenantService;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.tools.Collections;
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
    private final SysAttachBiz attachBiz;
    private final SysConfigBiz configBiz;
    private final SysAttachRepositoryFacade attachRepositoryFacade;
    private final SysTenantRepositoryFacade tenantRepositoryFacade;
    private final SysUserBiz userBiz;
    private final SysUserRepositoryFacade userRepositoryFacade;
    private final SysAuthBiz authBiz;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<TenantOptionsVo> tenantOptions() {
        return Collections.copyToList(tenantRepositoryFacade.queryTenantOptions(), TenantOptionsVo::fromTenant);
    }

    @Override
    public Page<TenantInfoVo> list(TenantQuery query, long pageIndex, long pageSize) throws Exception {
        Page<SysTenant> tenants = tenantRepositoryFacade.queryList(query, pageIndex, pageSize);
        List<TenantInfoVo> voList = Collections.copyToList(tenants.getRecords(), TenantInfoVo::fromTenant);
        Page<TenantInfoVo> page = new Page<>(tenants.getCurrent(), tenants.getSize(), tenants.getTotal());
        page.setRecords(voList);
        return page;
    }

    @Override
    public TenantInfoVo info(Integer tenantId) throws Exception {
        SysTenant tenant = tenantRepositoryFacade.queryById(tenantId);
        if (tenant == null) {
            return null;
        }
        TenantInfoVo vo = TenantInfoVo.fromTenant(tenant);
        if (tenant.getTenantLogo() != null && tenant.getTenantLogo().startsWith("/api/v1/attach/url/")) {
            String accessKey = tenant.getTenantLogo().substring(tenant.getTenantLogo().lastIndexOf('/') + 1);
            SysAttachOwner logo = attachRepositoryFacade.queryOwnerByAccessKey(accessKey);
            if (logo != null) {
                vo.setLogoOwnerId(logo.getId());
            }
        }
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void create(TenantCreate tenantCreate) {
        SysTenant tenant = tenantCreate.newTenant();
        tenant.setViewIndex("index_tenant");
        if (tenantCreate.getLogoOwnerId() != null) {
            AttachPto logo = attachRepositoryFacade.queryById(Access.tenantId(), tenantCreate.getLogoOwnerId());
            HttpAsserts.notNull(logo, BAD_REQUEST, "{admin.tenant.logo.invalid}");
            tenant.setTenantLogo("/api/v1/attach/url/" + logo.getAccessKey());
        }
        tenantBiz.create(tenant);
        configBiz.reset(tenant.getTenantId(), Access.userAccount(), Access.accessTime());
        if (tenantCreate.getLogoOwnerId() != null) {
            attachBiz.bindOwner(tenantCreate.getLogoOwnerId(), String.valueOf(tenant.getTenantId()),
                    OpModule.SYSTEM_TENANT, AttachType.LOGO, Access.userAccount(), Access.accessTime());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(TenantUpdate tenantUpdate) {
        SysTenant preTenant = tenantRepositoryFacade.queryById(tenantUpdate.getTenantId());
        if (preTenant == null) {
            return;
        }
        tenantUpdate.fillTenant(preTenant);
        preTenant.setUpdateBy(Access.userAccount());
        preTenant.setUpdateTime(Access.accessTime());
        String ownerId = String.valueOf(preTenant.getTenantId());
        // sys_attach_owner.id
        Long logoOwnerId = tenantUpdate.getLogoOwnerId();
        if (logoOwnerId != null) {
            AttachPto logo = attachRepositoryFacade.queryById(Access.tenantId(), logoOwnerId);
            HttpAsserts.notNull(logo, BAD_REQUEST, "{admin.tenant.logo.invalid}");
            attachBiz.bindOwner(logoOwnerId, ownerId, OpModule.SYSTEM_TENANT, AttachType.LOGO,
                    Access.userAccount(), Access.accessTime());
            preTenant.setTenantLogo("/api/v1/attach/url/" + logo.getAccessKey());
        } else if (tenantUpdate.isRemoveLogo()) {
            preTenant.setTenantLogo(null);
        }
        tenantBiz.update(preTenant);
        attachBiz.clearByOwner(ownerId, OpModule.SYSTEM_TENANT, AttachType.LOGO, logoOwnerId,
                Access.userAccount(), Access.accessTime());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateStatus(TenantStatusUpdate statusUpdate) {
        SysTenant tenant = tenantRepositoryFacade.queryById(statusUpdate.getTenantId());
        if (tenant == null) {
            return;
        }
        tenant.setUpdateBy(Access.userAccount());
        tenant.setUpdateTime(Access.accessTime());
        tenantBiz.updateStatus(tenant, statusUpdate.getStatus());
    }

    @Override
    public Page<TenantManagerVo> listManager(Integer tenantId, long pageIndex, long pageSize) {
        SysTenant tenant = tenantRepositoryFacade.queryById(tenantId);
        if (tenant == null) {
            return new Page<>(pageIndex, pageSize);
        }
        return tenantRepositoryFacade.queryListManager(tenantId, pageIndex, pageSize);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void grantManager(TenantManagerGrant managerGrant) {
        SysTenant tenant = tenantRepositoryFacade.queryById(managerGrant.getTenantId());
        HttpAsserts.notNull(tenant, BAD_REQUEST, "{admin.tenant.not.exist}");
        SysUser user = userRepositoryFacade.queryById(managerGrant.getUserId());
        HttpAsserts.notNull(user, BAD_REQUEST, "{admin.user.not.exist}");
        tenantBiz.grantManager(tenant, user, Access.userAccount(), Access.accessTime());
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
        userBiz.createUser(user);
        // 创建密码
        SysAuthPasswd passwd = new SysAuthPasswd();
        passwd.setUserId(user.getUserId());
        passwd.setPasswdHash(passwordEncoder.encode(managerCreate.getUserPasswd()));
        passwd.setPasswdAlgo(PasswdAlgo.BCRYPT);
        passwd.setNeedChange(1);
        passwd.setEffectiveTime(Access.accessTime());
        passwd.setChangeSource(PasswdSource.INITIAL);
        authBiz.createPasswd(passwd);
        // 授予租户管理员
        tenantBiz.grantManager(tenant, user, Access.userAccount(), Access.accessTime());
        // 同时作为访客加入公共租户
        tenantBiz.grantPublicVisitor(user, Access.userAccount(), Access.accessTime());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void removeManager(TenantManagerRemove managerRemove) {
        SysTenant tenant = tenantRepositoryFacade.queryById(managerRemove.getTenantId());
        if (tenant == null) {
            return;
        }
        tenantBiz.removeManager(tenant, managerRemove.getUserIds());
    }

    @Override
    public List<TenantManagerVo> managerCandidates(String keyword) {
        return userRepositoryFacade.queryManagerCandidates(keyword);
    }

}
