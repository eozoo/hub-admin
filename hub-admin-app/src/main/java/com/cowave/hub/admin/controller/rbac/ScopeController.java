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

import com.cowave.hub.admin.domain.rbac.entity.vo.ScopeTokenVo;
import com.cowave.hub.admin.domain.rbac.entity.SysScope;
import com.cowave.hub.admin.domain.rbac.entity.vo.ScopeVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.MenuVo;
import com.cowave.hub.admin.domain.rbac.entity.command.ScopeCreate;
import com.cowave.hub.admin.domain.rbac.entity.command.ScopeInfoUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.ScopeNameUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.ScopeReferenceCancel;
import com.cowave.hub.admin.domain.rbac.entity.vo.ScopeRoleVo;
import com.cowave.hub.admin.domain.rbac.entity.query.ScopeQuery;
import com.cowave.hub.admin.service.rbac.ScopeService;
import com.cowave.zoo.http.client.response.Response;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.cowave.zoo.framework.access.operation.Operation;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.CREATE;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.DELETE;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.EDIT;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.GRANT;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM_SCOPE;

/**
 * 数据权限
 * @order 8
 * @author shanhuiming
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/scope")
public class ScopeController {
    private final ScopeService scopeService;

    /**
     * 列表
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:scope:query')")
    @GetMapping
    public Response<Response.Page<SysScope>> list(ScopeQuery query,
                                                  @RequestParam(defaultValue = "1") long pageIndex,
                                                  @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(scopeService.list(query, pageIndex, pageSize));
    }

    /**
     * 详情
     *
     * @param scopeId 范围id
     */
    @PreAuthorize("@permits.hasPermit('sys:scope:query')")
    @GetMapping("/{scopeId}")
    public Response<ScopeVo> info(@PathVariable Integer scopeId) {
        return Response.success(scopeService.info(scopeId));
    }

    /**
     * 新增
     */
    @Operation(module = SYSTEM, type = SYSTEM_SCOPE, action = CREATE, desc = "新增数据权限")
    @PreAuthorize("@permits.hasPermit('sys:scope:create')")
    @PostMapping
    public Response<Void> create(@Validated @RequestBody ScopeCreate scopeCreate) {
        scopeService.create(scopeCreate);
        return Response.success();
    }

    /**
     * 删除
     *
     * @param scopeIds 范围id列表
     */
    @Operation(module = SYSTEM, type = SYSTEM_SCOPE, action = DELETE, desc = "删除数据权限")
    @PreAuthorize("@permits.hasPermit('sys:scope:delete')")
    @DeleteMapping("/{scopeIds}")
    public Response<Void> delete(@PathVariable List<Integer> scopeIds) {
        scopeService.delete(scopeIds);
        return Response.success();
    }

    /**
     * 修改
     */
    @Operation(module = SYSTEM, type = SYSTEM_SCOPE, action = EDIT, desc = "修改数据权限")
    @PreAuthorize("@permits.hasPermit('sys:scope:update')")
    @PatchMapping
    public Response<Void> update(@Validated @RequestBody ScopeNameUpdate nameUpdate) {
        scopeService.update(nameUpdate);
        return Response.success();
    }

    /**
     * 修改权限内容
     */
    @Operation(module = SYSTEM, type = SYSTEM_SCOPE, action = EDIT, desc = "修改数据权限规则")
    @PreAuthorize("@permits.hasPermit('sys:scope:update')")
    @PatchMapping("/content")
    public Response<Void> updateContent(@Validated @RequestBody ScopeInfoUpdate infoUpdate) {
        scopeService.updateContent(infoUpdate);
        return Response.success();
    }

    /**
     * 角色引用
     *
     * @param scopeId 范围id
     */
    @PreAuthorize("@permits.hasPermit('sys:scope:query')")
    @GetMapping("/{scopeId}/role")
    public Response<List<ScopeRoleVo>> roleReferences(@PathVariable Integer scopeId) {
        return Response.success(scopeService.roleReferences(scopeId));
    }

    /**
     * 令牌引用
     *
     * @param scopeId 范围id
     */
    @PreAuthorize("@permits.hasPermit('sys:scope:query')")
    @GetMapping("/{scopeId}/token")
    public Response<List<ScopeTokenVo>> tokenReferences(@PathVariable Integer scopeId) {
        return Response.success(scopeService.tokenReferences(scopeId));
    }

    /**
     * 解除角色引用
     */
    @Operation(module = SYSTEM, type = SYSTEM_SCOPE, action = GRANT, desc = "解除角色数据权限引用")
    @PreAuthorize("@permits.hasPermit('sys:scope:update')")
    @PatchMapping("/role")
    public Response<Void> cancelRoleReferences(@Validated @RequestBody ScopeReferenceCancel referenceCancel) {
        scopeService.cancelRoleReferences(referenceCancel);
        return Response.success();
    }

    /**
     * 适用菜单选项
     */
    @PreAuthorize("@permits.hasPermit('sys:scope:query') || @permits.hasPermit('sys:scope:create') || @permits.hasPermit('sys:scope:update')")
    @GetMapping("/menu/options")
    public Response<List<MenuVo>> menuOptions() {
        return Response.success(scopeService.menuOptions());
    }
}
