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

import com.cowave.hub.admin.domain.rbac.entity.dto.RoleNameDto;

import com.alibaba.excel.EasyExcel;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleMenuUpdate;
import com.cowave.hub.admin.domain.rbac.entity.query.RoleQuery;
import com.cowave.hub.admin.domain.rbac.entity.query.RoleUserQuery;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleUserUpdate;
import com.cowave.zoo.http.client.response.Response;
import com.cowave.zoo.framework.access.operation.Operation;
import com.cowave.zoo.framework.support.excel.write.ExcelIgnoreStyle;
import com.cowave.hub.admin.domain.rbac.entity.SysRole;
import com.cowave.hub.admin.domain.rbac.entity.vo.RoleInfoVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.RoleExportVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.RoleMenuVo;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleCreate;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleTemplateUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleStatusUpdate;
import com.cowave.hub.admin.domain.rbac.entity.dto.RoleUserDto;
import com.cowave.hub.admin.service.rbac.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static com.cowave.hub.admin.domain.sys.enums.OpAction.*;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM_ROLE;

/**
 * 角色管理
 * @order 6
 * @author shanhuiming
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/role")
public class RoleController {
    private final RoleService roleService;

    /**
     * 列表
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:role:query')")
    @GetMapping
    public Response<Response.Page<SysRole>> list(RoleQuery query,
                                                 @RequestParam(defaultValue = "1") long pageIndex,
                                                 @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(roleService.list(query, pageIndex, pageSize));
    }

    /**
     * 详情
     *
     * @param roleId 角色id
     */
    @PreAuthorize("@permits.hasPermit('sys:role:query')")
    @GetMapping("/{roleId}")
    public Response<RoleInfoVo> info(@PathVariable Integer roleId) {
        return Response.success(roleService.info(roleId));
    }

    /**
     * 新增
     */
    @Operation(module = SYSTEM, type = SYSTEM_ROLE, action = CREATE, desc = "新增角色：#{#roleCreate.roleName}")
    @PreAuthorize("@permits.hasPermit('sys:role:create')")
    @PostMapping
    public Response<Void> add(@Validated @RequestBody RoleCreate roleCreate) {
        roleService.add(roleCreate);
        return Response.success();
    }

    /**
     * 删除
     *
     * @param roleIds 角色id列表
     */
    @Operation(module = SYSTEM, type = SYSTEM_ROLE, action = DELETE, desc = "删除角色")
    @PreAuthorize("@permits.hasPermit('sys:role:delete')")
    @DeleteMapping("/{roleIds}")
    public Response<Void> delete(@PathVariable List<Integer> roleIds) {
        roleService.delete(roleIds);
        return Response.success();
    }

    /**
     * 修改
     */
    @Operation(module = SYSTEM, type = SYSTEM_ROLE, action = EDIT, desc = "修改角色：#{#roleUpdate.roleName}")
    @PreAuthorize("@permits.hasPermit('sys:role:update')")
    @PatchMapping
    public Response<Void> update(@Validated @RequestBody RoleUpdate roleUpdate) {
        roleService.update(roleUpdate);
        return Response.success();
    }

    /**
     * 修改状态
     */
    @PreAuthorize("@permits.hasPermit('sys:role:update')")
    @Operation(module = SYSTEM, type = SYSTEM_ROLE, action = STATUS, desc = "修改角色状态")
    @PatchMapping("/status")
    public Response<Void> updateStatus(@Validated @RequestBody RoleStatusUpdate statusUpdate) {
        roleService.updateStatus(statusUpdate);
        return Response.success();
    }

    /**
     * 菜单授权选项
     *
     * @param roleId 角色id
     */
    @PreAuthorize("@permits.hasPermit('sys:role:menus')")
    @GetMapping("/menus/{roleId}")
    public Response<List<RoleMenuVo>> menuOptions(@PathVariable Integer roleId) {
        return Response.success(roleService.menuOptions(roleId));
    }

    /**
     * 修改菜单授权
     */
    @Operation(module = SYSTEM, type = SYSTEM_ROLE, action = GRANT, desc = "修改角色权限")
    @PreAuthorize("@permits.hasPermit('sys:role:menus')")
    @PatchMapping("/menus")
    public Response<Void> updateMenus(@Validated @RequestBody RoleMenuUpdate roleUpdate) {
        roleService.updateMenus(roleUpdate);
        return Response.success();
    }

    /**
     * 导出
     */
    @PreAuthorize("@permits.hasPermit('sys:role:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, RoleQuery query) throws IOException {
        String fileName = URLEncoder.encode("角色数据", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        List<RoleExportVo> roleList = roleService.export(query);
        EasyExcel.write(response.getOutputStream(), RoleExportVo.class)
                .sheet("角色").registerWriteHandler(new ExcelIgnoreStyle()).doWrite(roleList);
    }

    /**
     * 角色模板选项
     */
    @PreAuthorize("@permits.hasPermit('sys:role:update')")
    @GetMapping("/template/options")
    public Response<List<SysRole>> templateOptions() {
        return Response.success(roleService.templateOptions());
    }

    /**
     * 设置角色模板
     */
    @Operation(module = SYSTEM, type = SYSTEM_ROLE, action = EDIT, desc = "修改模板角色")
    @PreAuthorize("@permits.hasPermit('sys:role:update')")
    @PatchMapping("/template")
    public Response<Void> updateTemplates(@Valid @RequestBody RoleTemplateUpdate templateUpdate) {
        roleService.updateTemplates(templateUpdate);
        return Response.success();
    }

    /**
     * 授权成员
     */
    @Operation(module = SYSTEM, type = SYSTEM_ROLE, action = GRANT, desc = "添加角色成员")
    @PreAuthorize("@permits.hasPermit('sys:role:members:grant')")
    @PostMapping("/user/grant")
    public Response<Void> grantUser(@Validated @RequestBody RoleUserUpdate roleUpdate) {
        roleService.grantUser(roleUpdate);
        return Response.success();
    }

    /**
     * 移除成员
     */
    @Operation(module = SYSTEM, type = SYSTEM_ROLE, action = GRANT, desc = "移除角色成员")
    @PreAuthorize("@permits.hasPermit('sys:role:members:cancel')")
    @PostMapping("/user/cancel")
    public Response<Void> cancelUser(@Validated @RequestBody RoleUserUpdate roleUpdate) {
        roleService.cancelUser(roleUpdate);
        return Response.success();
    }

    /**
     * 用户列表（已授权）
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:role:members:query')")
    @GetMapping("/users/authed")
    public Response<Response.Page<RoleUserDto>> getAuthedUser(@Valid RoleUserQuery query,
                                                              @RequestParam(defaultValue = "1") long pageIndex,
                                                              @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(roleService.getAuthedUser(query, pageIndex, pageSize));
    }

    /**
     * 用户列表（未授权）
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:role:members:query')")
    @GetMapping("/users/unAuthed")
    public Response<Response.Page<RoleUserDto>> getUnAuthedUser(@Valid RoleUserQuery query,
                                                                @RequestParam(defaultValue = "1") long pageIndex,
                                                                @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(roleService.getUnAuthedUser(query, pageIndex, pageSize));
    }

    /**
     * 角色名称
     *
     * @param roleIds 角色id列表
     */
    @GetMapping("/name/{roleIds}")
    public Response<List<String>> getNames(@PathVariable List<Integer> roleIds) {
        return Response.success(roleService.getNames(roleIds));
    }

    /**
     * 角色选项
     */
    @GetMapping("/options")
    public Response<List<RoleNameDto>> roleOptions() {
        return Response.success(roleService.roleOptions());
    }

}
