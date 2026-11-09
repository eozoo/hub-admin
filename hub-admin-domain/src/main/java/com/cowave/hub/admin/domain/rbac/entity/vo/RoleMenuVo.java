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
package com.cowave.hub.admin.domain.rbac.entity.vo;

import com.cowave.hub.admin.domain.rbac.entity.SysMenu;
import com.cowave.hub.admin.domain.rbac.entity.SysScope;
import com.cowave.zoo.tools.Converts;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class RoleMenuVo extends SysMenu {

    /**
     * 是否已授权
     */
    private boolean checked;

    /**
     * 已授权的数据范围id
     */
    private Integer scopeId;

    /**
     * 当前菜单可用及已授权的范围
     */
    private List<ScopeOption> scopes = new ArrayList<>();

    /**
     * 子菜单
     */
    private List<RoleMenuVo> children = new ArrayList<>();

    public static RoleMenuVo fromMenu(SysMenu menu) {
        return Converts.copyProperties(menu, RoleMenuVo.class);
    }

    @Getter
    @Setter
    public static class ScopeOption {

        /**
         * 数据范围id
         */
        private Integer scopeId;

        /**
         * 数据范围名称，空值表示原规则已不存在
         */
        private String scopeName;

        /**
         * 是否允许新选该范围
         */
        private boolean disabled;

        public static ScopeOption fromScope(SysScope scope) {
            ScopeOption option = new ScopeOption();
            option.setScopeId(scope.getScopeId());
            option.setScopeName(scope.getScopeName());
            return option;
        }
    }
}
