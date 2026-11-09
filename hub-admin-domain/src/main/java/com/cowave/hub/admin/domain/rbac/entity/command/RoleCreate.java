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

import com.cowave.hub.admin.domain.rbac.entity.SysRole;
import com.cowave.zoo.tools.Converts;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class RoleCreate {

    /**
     * 角色名称
     */
    @NotBlank(message = "{admin.role.name.null}")
    @Size(max = 64)
    private String roleName;

    /**
     * 角色编码
     */
    @NotBlank(message = "{admin.role.code.null}")
    @Size(max = 100)
    private String roleCode;

    /**
     * 角色类型
     */
    @Size(max = 64)
    private String roleType;

    /**
     * 备注
     */
    @Size(max = 200)
    private String remark;

    public SysRole newRole() {
        SysRole role = Converts.copyProperties(this, SysRole.class);
        role.setRoleName(roleName.trim());
        role.setRoleCode(roleCode.trim());
        return role;
    }

}
