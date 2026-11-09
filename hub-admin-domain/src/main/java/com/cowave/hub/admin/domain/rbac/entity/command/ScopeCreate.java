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

import com.cowave.hub.admin.domain.rbac.entity.SysScope;
import com.cowave.zoo.tools.Converts;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class ScopeCreate {

    /**
     * 范围名称
     */
    @NotBlank(message = "{admin.scope.name.null}")
    @Size(max = 255)
    private String scopeName;

    /**
     * 范围规则
     */
    @NotNull(message = "{admin.scope.content.null}")
    private Map<String, Object> scopeContent = new LinkedHashMap<>();

    /**
     * 适用目录和菜单id，覆盖下级操作
     */
    @NotEmpty(message = "{admin.scope.menus.null}")
    private Set<@NotNull(message = "{admin.scope.menu.invalid}") Integer> menuIds;

    /**
     * 备注
     */
    @Size(max = 200)
    private String remark;

    public SysScope newScope() {
        return Converts.copyProperties(this, SysScope.class);
    }
}
