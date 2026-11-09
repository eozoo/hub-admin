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

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class ScopeReferenceCancel {

    /**
     * 范围id
     */
    @NotNull(message = "{admin.scope.id.null}")
    @Positive
    private Integer scopeId;

    /**
     * 需要解除范围的角色菜单授权
     */
    @NotEmpty(message = "{admin.scope.references.null}")
    private List<@Valid @NotNull Reference> references;

    @Getter
    @Setter
    public static class Reference {

        /**
         * 角色id
         */
        @NotNull(message = "{admin.role.id.null}")
        @Positive
        private Integer roleId;

        /**
         * 菜单id
         */
        @NotNull(message = "{admin.menu.id.null}")
        @Positive
        private Integer menuId;
    }
}
