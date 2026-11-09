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
/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.cowave.hub.admin.domain.rbac.entity.dto;

import com.cowave.hub.admin.domain.rbac.enums.AccountType;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class TenantAccessDto {

    /**
     * 当前租户 ID
     */
    private Integer tenantId;

    /**
     * 当前租户编码
     */
    private String tenantCode;

    /**
     * 账号类型
     */
    private AccountType userType;

    /**
     * 租户内用户编码
     */
    private String userCode;

    /**
     * 用户名称
     */
    private String userName;

    /**
     * 主部门 ID
     */
    private Integer deptId;

    /**
     * 主部门编码
     */
    private String deptCode;

    /**
     * 主部门名称
     */
    private String deptName;
}
