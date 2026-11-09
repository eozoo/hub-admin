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
package com.cowave.hub.admin.domain.rbac.entity.vo;

import com.cowave.hub.admin.domain.rbac.entity.SysMenu;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.cowave.zoo.tools.Collections;
import lombok.Getter;
import lombok.Setter;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author shanhuiming
 */
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class Route {

    /**
     * 路由名称
     */
    private String name;

    /**
     * 路由路径
     */
    private String path;

    /**
     * 是否隐藏菜单
     */
    private boolean hidden;

    /**
     * 重定向地址
     */
    private String redirect;

    /**
     * 前端组件路径
     */
    private String component;

    /**
     * 路由查询参数
     */
    private String query;

    /**
     * 是否始终显示父菜单
     */
    private Boolean alwaysShow;

    /**
     * 路由展示元信息
     */
    private RouteMeta meta;

    /**
     * 子路由
     */
    private List<Route> children;

    /**
     * 按菜单原有顺序构建路由树，不修改菜单实体
     */
    public static List<Route> fromMenus(List<SysMenu> menus) {
        Map<Integer, List<SysMenu>> menusByParent = Collections.filterGroupToMap(menus,
                SysMenu::getParentId, menu -> menu.getParentId() != null);
        return fromMenus(menusByParent, 0);
    }

    private static List<Route> fromMenus(Map<Integer, List<SysMenu>> menusByParent, Integer parentId) {
        List<Route> routes = new ArrayList<>();
        for (SysMenu menu : menusByParent.getOrDefault(parentId, List.of())) {
            Route route = new Route();
            route.setHidden(Objects.equals(menu.getIsVisible(), 0) || "L".equals(menu.getMenuType()));
            route.setName(menu.routeName());
            route.setPath(menu.routePath());
            route.setComponent(menu.routeComponent());
            route.setQuery(menu.getMenuParam());
            route.setMeta(new RouteMeta(menu.getMenuName(), menu.getMenuIcon(),
                    Objects.equals(menu.getIsCache(), 0), menu.getMenuPath()));

            List<SysMenu> children = menusByParent.getOrDefault(menu.getMenuId(), List.of());
            if (!children.isEmpty() && "M".equals(menu.getMenuType())) {
                route.setAlwaysShow(true);
                route.setRedirect("noRedirect");
                route.setChildren(fromMenus(menusByParent, menu.getMenuId()));
            } else if (menu.ifMenuFrame()) {
                route.setMeta(null);
                Route child = new Route();
                child.setPath(menu.getMenuPath());
                child.setComponent(menu.getComponent());
                child.setName(StringUtils.capitalize(menu.getMenuPath()));
                child.setMeta(new RouteMeta(menu.getMenuName(), menu.getMenuIcon(),
                        Objects.equals(menu.getIsCache(), 0), menu.getMenuPath()));
                child.setQuery(menu.getMenuParam());
                route.setChildren(List.of(child));
            } else if (Objects.equals(menu.getParentId(), 0) && menu.ifInnerLink()) {
                route.setMeta(new RouteMeta(menu.getMenuName(), menu.getMenuIcon()));
                route.setPath("/");
                Route child = new Route();
                String path = StringUtils.removeStart(menu.getMenuPath(), "http://");
                path = StringUtils.removeStart(path, "https://");
                child.setPath(path);
                child.setComponent("InnerLink");
                child.setName(StringUtils.capitalize(path));
                child.setMeta(new RouteMeta(menu.getMenuName(), menu.getMenuIcon(), menu.getMenuPath()));
                route.setChildren(List.of(child));
            }
            routes.add(route);
        }
        return routes;
    }
}
