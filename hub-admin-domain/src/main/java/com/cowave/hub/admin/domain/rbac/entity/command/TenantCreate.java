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
package com.cowave.hub.admin.domain.rbac.entity.command;

import com.cowave.hub.admin.domain.rbac.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac.enums.TenantType;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class TenantCreate {

    /**
     * 租户编码
     */
    @NotBlank(message = "{admin.tenant.id.null}")
    @Size(max = 64)
    @Pattern(regexp = "[a-zA-Z0-9_-]+", message = "{admin.tenant.code.invalid}")
    private String tenantCode;

    /**
     * 租户名称
     */
    @NotBlank(message = "{admin.tenant.name.null}")
    @Size(max = 128)
    private String tenantName;

    /**
     * Logo附件关联ID
     */
    @Positive
    private Long logoOwnerId;

    /**
     * 租户类型
     */
    @NotNull(message = "{admin.tenant.type.null}")
    private TenantType tenantType;

    /**
     * 用户上限，0表示不限制
     */
    @NotNull(message = "{admin.tenant.limit.null}")
    @Min(0)
    private Integer userLimit;

    /**
     * 到期时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date expireTime;

    /**
     * 页面标题
     */
    @NotBlank(message = "{admin.tenant.title.null}")
    @Size(max = 64)
    private String title;

    /**
     * 租户域名
     */
    @Size(max = 255)
    private String tenantDomain;

    /**
     * 联系人
     */
    @Size(max = 128)
    private String tenantUser;

    /**
     * 联系地址
     */
    @Size(max = 256)
    private String tenantAddr;

    /**
     * 联系电话
     */
    @Size(max = 64)
    private String tenantPhone;

    /**
     * 联系邮箱
     */
    @Email
    @Size(max = 128)
    private String tenantEmail;

    /**
     * 备注
     */
    @Size(max = 200)
    private String remark;

    public SysTenant newTenant() {
        SysTenant tenant = new SysTenant();
        tenant.setTenantCode(tenantCode);
        tenant.setTenantType(tenantType);
        fillTenant(tenant);
        return tenant;
    }

    public void fillTenant(SysTenant tenant) {
        tenant.setTenantName(tenantName);
        tenant.setUserLimit(userLimit);
        tenant.setExpireTime(expireTime);
        tenant.setTitle(title);
        tenant.setTenantDomain(tenantDomain);
        tenant.setTenantUser(tenantUser);
        tenant.setTenantAddr(tenantAddr);
        tenant.setTenantPhone(tenantPhone);
        tenant.setTenantEmail(tenantEmail);
        tenant.setRemark(remark);
    }
}
