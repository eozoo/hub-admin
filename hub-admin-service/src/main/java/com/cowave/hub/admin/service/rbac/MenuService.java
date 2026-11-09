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
package com.cowave.hub.admin.service.rbac;

import com.cowave.hub.admin.domain.rbac.entity.SysMenu;
import com.cowave.hub.admin.domain.rbac.entity.command.MenuCreate;
import com.cowave.hub.admin.domain.rbac.entity.command.MenuUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.MenuStatusUpdate;
import com.cowave.hub.admin.domain.rbac.entity.query.MenuQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.MenuVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.MenuExportVo;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface MenuService {

    /**
     * 菜单树
     */
    List<MenuVo> tree();

    /**
     * 列表
     */
    List<MenuVo> list(MenuQuery query);

    /**
     * 详情
     */
    SysMenu info(Integer menuId);

    /**
     * 新增
     */
    void add(MenuCreate menuCreate);

    /**
     * 删除
     */
    void delete(Integer menuId);

    /**
     * 修改
     */
    void update(MenuUpdate menuUpdate);

    /**
     * 修改状态
     */
    void updateStatus(MenuStatusUpdate statusUpdate);

    /**
     * 导出
     */
    List<MenuExportVo> export(MenuQuery query);
}
