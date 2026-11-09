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
package com.cowave.hub.admin.domain.rbac.entity.dto;

import com.cowave.hub.admin.domain.rbac.entity.SysScope;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class ApiPermitMenu {

    /**
     * 菜单 ID
     */
    private Integer menuId;

    /**
     * 父菜单 ID
     */
    private Integer parentId;

    /**
     * 菜单名称
     */
    private String menuName;

    /**
     * 菜单类型
     */
    private String menuType;

    /**
     * 权限符
     */
    private String menuPermit;

    /**
     * 角色授权数据范围
     */
    private Integer scopeId;

    /**
     * 可选数据范围
     */
    private List<SysScope> scopes;
}
