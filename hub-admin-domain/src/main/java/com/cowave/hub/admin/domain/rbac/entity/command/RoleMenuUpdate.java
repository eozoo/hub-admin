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

import com.cowave.hub.admin.domain.rbac.entity.SysRoleMenu;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class RoleMenuUpdate {

    /**
     * 角色id
     */
    @NotNull(message = "{admin.role.id.null}")
    @Positive
    private Integer roleId;

    /**
     * 菜单及范围，空集合清除全部菜单授权
     */
    @NotNull(message = "{admin.menu.ids.null}")
    private List<@Valid @NotNull MenuScope> menuScopes = new ArrayList<>();

    @Getter
    @Setter
    public static class MenuScope {

        /**
         * 菜单id
         */
        @NotNull(message = "{admin.menu.id.null}")
        @Positive
        private Integer menuId;

        /**
         * 数据范围id，空值表示不设置范围
         */
        @Positive
        private Integer scopeId;

        public SysRoleMenu newRoleMenu(Integer tenantId, Integer roleId) {
            SysRoleMenu relation = new SysRoleMenu();
            relation.setTenantId(tenantId);
            relation.setRoleId(roleId);
            relation.setMenuId(menuId);
            relation.setScopeId(scopeId);
            return relation;
        }
    }

}
