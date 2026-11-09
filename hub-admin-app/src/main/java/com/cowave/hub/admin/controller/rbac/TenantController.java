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

import com.cowave.hub.admin.domain.rbac.entity.query.TenantQuery;
import com.cowave.hub.admin.domain.rbac.entity.command.*;
import com.cowave.hub.admin.domain.rbac.entity.vo.TenantInfoVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.TenantManagerVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.TenantOptionsVo;
import com.cowave.zoo.http.client.response.Response;
import com.cowave.hub.admin.service.rbac.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.cowave.zoo.framework.access.operation.Operation;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.CREATE;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.EDIT;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.GRANT;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.STATUS;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM_TENANT;

/**
 * 租户管理
 * @order 1
 * @author shanhuiming
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/tenant")
public class TenantController {
    private final TenantService tenantService;

    /**
     * 列表
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:tenant:query')")
    @GetMapping
    public Response<Response.Page<TenantInfoVo>> list(@RequestParam(defaultValue = "1") long pageIndex,
                                                      @RequestParam(defaultValue = "10") long pageSize,
                                                      TenantQuery query) throws Exception {
        return Response.page(tenantService.list(query, pageIndex, pageSize));
    }

    /**
     * 详情
     *
     * @param tenantId 租户id
     */
    @PreAuthorize("@permits.hasPermit('sys:tenant:query')")
    @GetMapping("/{tenantId}")
    public Response<TenantInfoVo> info(@PathVariable Integer tenantId) throws Exception {
        return Response.success(tenantService.info(tenantId));
    }

    /**
     * 新增
     */
    @Operation(module = SYSTEM, type = SYSTEM_TENANT, action = CREATE, desc = "新增租户")
    @PreAuthorize("@permits.hasPermit('sys:tenant:create')")
    @PostMapping
    public Response<Void> create(@Validated @RequestBody TenantCreate tenantCreate) {
        tenantService.create(tenantCreate);
        return Response.success();
    }

    /**
     * 修改
     */
    @Operation(module = SYSTEM, type = SYSTEM_TENANT, action = EDIT, desc = "修改租户")
    @PreAuthorize("@permits.hasPermit('sys:tenant:update')")
    @PatchMapping
    public Response<Void> update(@Validated @RequestBody TenantUpdate tenantUpdate) {
        tenantService.update(tenantUpdate);
        return Response.success();
    }

    /**
     * 修改状态
     */
    @Operation(module = SYSTEM, type = SYSTEM_TENANT, action = STATUS, desc = "修改租户状态")
    @PreAuthorize("@permits.hasPermit('sys:tenant:status')")
    @PatchMapping("/status")
    public Response<Void> updateStatus(@Validated @RequestBody TenantStatusUpdate statusUpdate) {
        tenantService.updateStatus(statusUpdate);
        return Response.success();
    }

    /**
     * 租户选项
     */
    @GetMapping("/options")
    public Response<List<TenantOptionsVo>> tenantOptions() {
        return Response.success(tenantService.tenantOptions());
    }

    /**
     * 管理员列表
     *
     * @param tenantId 租户id
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:tenant:manager:query')")
    @GetMapping("/manager/{tenantId}")
    public Response<Response.Page<TenantManagerVo>> listManager(@PathVariable Integer tenantId,
                                                                @RequestParam(defaultValue = "1") long pageIndex,
                                                                @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(tenantService.listManager(tenantId, pageIndex, pageSize));
    }

    /**
     * 授权管理员
     */
    @Operation(module = SYSTEM, type = SYSTEM_TENANT, action = GRANT, desc = "新增租户管理员")
    @PreAuthorize("@permits.hasPermit('sys:tenant:manager:create')")
    @PostMapping("/manager/grant")
    public Response<Void> grantManager(@Validated @RequestBody TenantManagerGrant managerGrant) {
        tenantService.grantManager(managerGrant);
        return Response.success();
    }

    /**
     * 移除管理员
     */
    @Operation(module = SYSTEM, type = SYSTEM_TENANT, action = GRANT, desc = "移除租户管理员")
    @PreAuthorize("@permits.hasPermit('sys:tenant:manager:remove')")
    @PatchMapping("/manager/remove")
    public Response<Void> removeManager(@Validated @RequestBody TenantManagerRemove managerRemove) {
        tenantService.removeManager(managerRemove);
        return Response.success();
    }

    /**
     * 管理员选项（未授权）
     *
     * @param keyword 用户搜索关键词
     */
    @PreAuthorize("@permits.hasPermit('sys:tenant:manager:create')")
    @GetMapping("/manager/options")
    public Response<List<TenantManagerVo>> managerOptions(String keyword) {
        return Response.success(tenantService.managerOptions(keyword));
    }
}
