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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class TenantUpdate extends TenantCreate {

    /**
     * 租户Id
     */
    @NotNull(message = "{admin.tenant.id.null}")
    @Positive
    private Integer tenantId;

    /**
     * 是否移除现有 Logo，默认保留
     */
    private boolean removeLogo;

    @Override
    public SysTenant newTenant() {
        SysTenant tenant = super.newTenant();
        tenant.setTenantId(tenantId);
        return tenant;
    }
}
