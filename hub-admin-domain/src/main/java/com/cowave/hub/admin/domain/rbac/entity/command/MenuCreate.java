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

import com.cowave.hub.admin.domain.rbac.entity.SysMenu;
import com.cowave.zoo.tools.Converts;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class MenuCreate {

    /**
     * 父菜单id，0表示根节点
     */
    @NotNull(message = "{admin.menu.parent.null}")
    @Min(0)
    private Integer parentId = 0;

    /**
     * 菜单名称
     */
    @NotBlank(message = "{admin.menu.name.null}")
    @Size(max = 64)
    private String menuName;

    /**
     * 菜单类型
     */
    @NotBlank(message = "{admin.menu.type.null}")
    @Pattern(regexp = "M|C|B")
    private String menuType;

    /**
     * 显示顺序
     */
    @NotNull(message = "{admin.menu.order.null}")
    @Min(0)
    private Integer menuOrder = 0;

    /**
     * 权限标识
     */
    @Size(max = 255)
    private String menuPermit;

    /**
     * 路由地址
     */
    @Size(max = 255)
    private String menuPath;

    /**
     * 路由参数
     */
    @Size(max = 255)
    private String menuParam;

    /**
     * 菜单图标
     */
    @Size(max = 100)
    private String menuIcon;

    /**
     * 组件路径
     */
    @Size(max = 255)
    private String component;


    /**
     * 是否内部链接
     */
    @NotNull(message = "{admin.menu.flag.null}")
    @Min(0)
    @Max(1)
    private Integer isFrame = 1;

    /**
     * 是否缓存
     */
    @NotNull(message = "{admin.menu.flag.null}")
    @Min(0)
    @Max(1)
    private Integer isCache = 1;

    /**
     * 是否显示
     */
    @NotNull(message = "{admin.menu.flag.null}")
    @Min(0)
    @Max(1)
    private Integer isVisible = 1;

    /**
     * 是否需要角色授权
     */
    @NotNull(message = "{admin.menu.flag.null}")
    @Min(0)
    @Max(1)
    private Integer isProtected = 1;

    /**
     * 是否新租户模板，仅系统租户可设置
     */
    @NotNull(message = "{admin.menu.flag.null}")
    @Min(0)
    @Max(1)
    private Integer isTemplate = 0;

    /**
     * 备注
     */
    @Size(max = 255)
    private String remark;

    public SysMenu newMenu() {
        SysMenu menu = Converts.copyProperties(this, SysMenu.class);
        if (!"C".equals(menuType)) {
            menu.setComponent(null);
            menu.setMenuParam(null);
        }
        if ("B".equals(menuType)) {
            menu.setMenuPath(null);
            menu.setMenuIcon(null);
        }
        return menu;
    }
}
