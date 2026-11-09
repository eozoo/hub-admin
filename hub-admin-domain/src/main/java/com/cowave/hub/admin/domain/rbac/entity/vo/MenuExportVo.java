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

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.cowave.hub.admin.domain.rbac.entity.SysMenu;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.zoo.framework.support.excel.EnumValConverter;
import com.cowave.zoo.tools.Converts;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
@ExcelIgnoreUnannotated
@ColumnWidth(24)
public class MenuExportVo {

    /**
     * 菜单id
     */
    @ExcelProperty("菜单id")
    private Integer menuId;

    /**
     * 父菜单id
     */
    @ExcelProperty("父菜单id")
    private Integer parentId;

    /**
     * 菜单名称
     */
    @ExcelProperty("菜单名称")
    private String menuName;

    /**
     * 菜单类型
     */
    @ExcelProperty("菜单类型")
    private String menuType;

    /**
     * 显示顺序
     */
    @ExcelProperty("显示顺序")
    private Integer menuOrder;

    /**
     * 权限标识
     */
    @ExcelProperty("权限标识")
    private String menuPermit;

    /**
     * 路由地址
     */
    @ExcelProperty("路由地址")
    private String menuPath;

    /**
     * 组件路径
     */
    @ExcelProperty("组件路径")
    private String component;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态", converter = EnumValConverter.class)
    private EnableStatus menuStatus;

    public static MenuExportVo fromMenu(SysMenu menu) {
        MenuExportVo vo = Converts.copyProperties(menu, MenuExportVo.class);
        vo.setMenuType(switch (menu.getMenuType()) {
            case "M" -> "目录";
            case "C" -> "菜单";
            default -> "按钮";
        });
        return vo;
    }
}
