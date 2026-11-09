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
import com.cowave.hub.admin.domain.auth.biz.UserTokenBiz;
import com.cowave.hub.admin.domain.rbac.biz.TenantBiz;
import com.cowave.hub.admin.domain.rbac.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.entity.command.*;
import com.cowave.hub.admin.domain.rbac.entity.query.TenantQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.TenantInfoVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.TenantManagerVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.TenantOptionsVo;
import com.cowave.hub.admin.domain.rbac.repository.facade.TenantRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.repository.facade.UserRepositoryFacade;
import com.cowave.hub.admin.domain.sys.biz.AttachBiz;
import com.cowave.hub.admin.domain.sys.biz.ConfigBiz;
import com.cowave.hub.admin.domain.sys.entity.SysAttachOwner;
import com.cowave.hub.admin.domain.sys.entity.dto.AttachDto;
import com.cowave.hub.admin.domain.sys.enums.AttachType;
import com.cowave.hub.admin.domain.sys.enums.OpModule;
import com.cowave.hub.admin.domain.sys.repository.facade.AttachRepositoryFacade;
import com.cowave.hub.admin.service.rbac.TenantService;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.cowave.zoo.framework.access.operation.OperationContext;
import com.cowave.hub.admin.domain.sys.entity.bo.OperationChangeBo;
import java.util.Map;
import java.util.HashMap;
import com.cowave.zoo.tools.Converts;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class TenantServiceImpl implements TenantService {
    private final UserTokenBiz tokenPermissionBiz;
    private final TenantBiz tenantBiz;
    private final AttachBiz attachBiz;
    private final ConfigBiz configBiz;
    private final AttachRepositoryFacade attachRepositoryFacade;
    private final TenantRepositoryFacade tenantRepositoryFacade;
    private final UserRepositoryFacade userRepositoryFacade;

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
            AttachDto logo = attachRepositoryFacade.queryById(Access.tenantId(), tenantCreate.getLogoOwnerId());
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
        OperationContext.prepareContent(Converts.copyProperties(preTenant, SysTenant.class));
        tenantUpdate.fillTenant(preTenant);
        preTenant.setUpdateBy(Access.userAccount());
        preTenant.setUpdateTime(Access.accessTime());
        String ownerId = String.valueOf(preTenant.getTenantId());
        // sys_attach_owner.id
        Long logoOwnerId = tenantUpdate.getLogoOwnerId();
        if (logoOwnerId != null) {
            AttachDto logo = attachRepositoryFacade.queryById(Access.tenantId(), logoOwnerId);
            HttpAsserts.notNull(logo, BAD_REQUEST, "{admin.tenant.logo.invalid}");
            attachBiz.bindOwner(logoOwnerId, ownerId, OpModule.SYSTEM_TENANT, AttachType.LOGO,
                    Access.userAccount(), Access.accessTime());
            preTenant.setTenantLogo("/api/v1/attach/url/" + logo.getAccessKey());
        } else if (tenantUpdate.isRemoveLogo()) {
            preTenant.setTenantLogo(null);
        }
        tenantBiz.update(preTenant);
        // 普通资料编辑保留原 Logo；只有更换或明确移除时才清理旧关联。
        if (logoOwnerId != null || tenantUpdate.isRemoveLogo()) {
            attachBiz.clearByOwner(ownerId, OpModule.SYSTEM_TENANT, AttachType.LOGO, logoOwnerId,
                    Access.userAccount(), Access.accessTime());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateStatus(TenantStatusUpdate statusUpdate) {
        SysTenant tenant = tenantRepositoryFacade.queryById(statusUpdate.getTenantId());
        if (tenant == null) {
            return;
        }
        OperationContext.prepareContent(Converts.copyProperties(tenant, SysTenant.class));
        tenant.setUpdateBy(Access.userAccount());
        tenant.setUpdateTime(Access.accessTime());
        tenantBiz.updateStatus(tenant, statusUpdate.getStatus());
    }

    @Override
    public List<TenantOptionsVo> tenantOptions() {
        return Collections.copyToList(tenantRepositoryFacade.queryTenantOptions(), TenantOptionsVo::fromTenant);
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
        SysUser user = userRepositoryFacade.queryAccountById(managerGrant.getUserId());
        HttpAsserts.notNull(user, BAD_REQUEST, "{admin.user.not.exist}");
        OperationContext.prepareContent(new OperationChangeBo(Map.of("tenantName", tenant.getTenantName()),
                Map.of("userId", user.getUserId()), Map.of("userId", Map.of(String.valueOf(user.getUserId()), user.getUserName()))));
        tenantBiz.grantManager(tenant, user, Access.userAccount(), Access.accessTime());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void removeManager(TenantManagerRemove managerRemove) {
        SysTenant tenant = tenantRepositoryFacade.queryById(managerRemove.getTenantId());
        if (tenant == null) {
            return;
        }
        Map<String, String> userNames = new HashMap<>();
        userRepositoryFacade.queryAccountsByIds(managerRemove.getUserIds()).forEach(
                user -> userNames.put(String.valueOf(user.getUserId()), user.getUserName()));
        OperationContext.prepareContent(new OperationChangeBo(Map.of("tenantName", tenant.getTenantName()),
                Map.of("userIds", managerRemove.getUserIds()), Map.of("userId", userNames)));
        tenantBiz.removeManager(tenant, managerRemove.getUserIds());
        tokenPermissionBiz.markAffectedTokens(tenant.getTenantId(), managerRemove.getUserIds());
    }

    @Override
    public List<TenantManagerVo> managerOptions(String keyword) {
        return userRepositoryFacade.queryManagerOptions(keyword);
    }
}
