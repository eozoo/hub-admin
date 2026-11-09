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
package com.cowave.hub.admin.controller.rbac;

import com.cowave.hub.admin.domain.rbac.entity.vo.MenuVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.MenuExportVo;
import com.cowave.hub.admin.domain.rbac.entity.command.MenuCreate;
import com.cowave.hub.admin.domain.rbac.entity.command.MenuUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.MenuStatusUpdate;
import com.cowave.hub.admin.domain.rbac.entity.query.MenuQuery;
import com.alibaba.excel.EasyExcel;
import com.cowave.zoo.http.client.response.Response;
import com.cowave.zoo.framework.support.excel.write.ExcelIgnoreStyle;
import com.cowave.hub.admin.domain.rbac.entity.SysMenu;
import com.cowave.hub.admin.service.rbac.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import com.cowave.zoo.framework.access.operation.Operation;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.CREATE;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.DELETE;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.EDIT;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.STATUS;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM_MENU;

/**
 * 菜单管理
 * @order 7
 * @author shanhuiming
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/menu")
public class MenuController {
    private final MenuService menuService;

    /**
     * 菜单树
     */
    @PreAuthorize("@permits.hasPermit('sys:menu:query') || @permits.hasPermit('sys:menu:create') || @permits.hasPermit('sys:menu:update')")
    @GetMapping("/tree")
    public Response<List<MenuVo>> tree() {
        return Response.success(menuService.tree());
    }

    /**
     * 列表
     */
    @PreAuthorize("@permits.hasPermit('sys:menu:query')")
    @GetMapping
    public Response<Response.Page<MenuVo>> list(MenuQuery query) {
        return Response.page(menuService.list(query));
    }

    /**
     * 详情
     *
     * @param menuId 菜单id
     */
    @PreAuthorize("@permits.hasPermit('sys:menu:query')")
    @GetMapping("/{menuId}")
    public Response<SysMenu> info(@PathVariable Integer menuId) {
        return Response.success(menuService.info(menuId));
    }

    /**
     * 新增
     */
    @Operation(module = SYSTEM, type = SYSTEM_MENU, action = CREATE, desc = "新增菜单")
    @PreAuthorize("@permits.hasPermit('sys:menu:create')")
    @PostMapping
    public Response<Void> add(@Validated @RequestBody MenuCreate menuCreate) {
        menuService.add(menuCreate);
        return Response.success();
    }

    /**
     * 删除
     *
     * @param menuId 菜单id
     */
    @Operation(module = SYSTEM, type = SYSTEM_MENU, action = DELETE, desc = "删除菜单")
    @PreAuthorize("@permits.hasPermit('sys:menu:delete')")
    @DeleteMapping("/{menuId}")
    public Response<Void> delete(@PathVariable Integer menuId) {
        menuService.delete(menuId);
        return Response.success();
    }

    /**
     * 修改
     */
    @Operation(module = SYSTEM, type = SYSTEM_MENU, action = EDIT, desc = "修改菜单")
    @PreAuthorize("@permits.hasPermit('sys:menu:update')")
    @PatchMapping
    public Response<Void> update(@Validated @RequestBody MenuUpdate menuUpdate) {
        menuService.update(menuUpdate);
        return Response.success();
    }

    /**
     * 修改状态
     */
    @Operation(module = SYSTEM, type = SYSTEM_MENU, action = STATUS, desc = "修改菜单状态")
    @PreAuthorize("@permits.hasPermit('sys:menu:update')")
    @PatchMapping("/status")
    public Response<Void> updateStatus(@Validated @RequestBody MenuStatusUpdate statusUpdate) {
        menuService.updateStatus(statusUpdate);
        return Response.success();
    }

    /**
     * 导出
     */
    @PreAuthorize("@permits.hasPermit('sys:menu:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, MenuQuery query) throws IOException {
        String fileName = URLEncoder.encode("菜单数据", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        List<MenuExportVo> menuList = menuService.export(query);
        EasyExcel.write(response.getOutputStream(), MenuExportVo.class)
                .sheet("菜单").registerWriteHandler(new ExcelIgnoreStyle()).doWrite(menuList);
    }
}
