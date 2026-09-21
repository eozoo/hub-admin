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

import com.cowave.hub.admin.domain.rbac2.entity.query.TenantQuery;
import com.cowave.hub.admin.domain.rbac2.entity.command.*;
import com.cowave.hub.admin.domain.rbac2.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac2.entity.vo.TenantManagerVo;
import com.cowave.hub.admin.domain.rbac2.entity.vo.TenantOptionsVo;
import com.cowave.zoo.http.client.response.Response;
import com.cowave.hub.admin.service.rbac.SysTenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

/**
 * 租户
 * @order 1
 * @author shanhuiming
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/tenant")
public class SysTenantController {

    private final SysTenantService tenantService;

    /**
     * 租户选项
     */
    @GetMapping("/options")
    public Response<List<TenantOptionsVo>> tenantOptions() {
        return Response.success(tenantService.queryTenantOptions());
    }

    /**
     * 列表
     */
    @PreAuthorize("@permits.hasPermit('sys:tenant:query')")
    @GetMapping
    public Response<Response.Page<SysTenant>> list(
            @RequestParam(name = "pageIndex", defaultValue = "1") @Min(1) long pageIndex,
            @RequestParam(name = "pageSize", defaultValue = "10") @Min(1) @Max(100) long pageSize,
            TenantQuery query) {
        return Response.page(tenantService.list(query, pageIndex, pageSize));
    }

    /**
     * 详情
     */
    @PreAuthorize("@permits.hasPermit('sys:tenant:query')")
    @GetMapping("/{tenantId}")
    public Response<SysTenant> info(@PathVariable(name = "tenantId") Integer tenantId) {
        return Response.success(tenantService.info(tenantId));
    }

    /**
     * 新增
     */
    @PreAuthorize("@permits.hasPermit('sys:tenant:create')")
    @PostMapping
    public Response<Void> create(@Validated @RequestBody TenantCreate tenantCreate) {
        tenantService.create(tenantCreate);
        return Response.success();
    }

    /**
     * 修改
     */
    @PreAuthorize("@permits.hasPermit('sys:tenant:edit')")
    @PatchMapping
    public Response<Void> edit(@Validated @RequestBody TenantUpdate tenantUpdate) {
        tenantService.edit(tenantUpdate);
        return Response.success();
    }

    /**
     * 修改状态
     */
    @PreAuthorize("@permits.hasPermit('sys:tenant:status')")
    @PatchMapping("/status")
    public Response<Void> updateStatus(@Validated @RequestBody TenantStatusUpdate statusUpdate) {
        tenantService.updateStatus(statusUpdate);
        return Response.success();
    }

    /**
     * 管理员列表
     */
    @PreAuthorize("@permits.hasPermit('sys:tenant:manager:query')")
    @GetMapping("/manager/{tenantId}")
    public Response<Response.Page<TenantManagerVo>> listManager(
            @PathVariable(name = "tenantId") Integer tenantId,
            @RequestParam(name = "pageIndex", defaultValue = "1") @Min(1) long pageIndex,
            @RequestParam(name = "pageSize", defaultValue = "10") @Min(1) @Max(100) long pageSize) {
        return Response.page(tenantService.listManager(tenantId, pageIndex, pageSize));
    }

    /**
     * 授予账号租户管理员
     */
    @PreAuthorize("@permits.hasPermit('sys:tenant:manager:create')")
    @PostMapping("/manager/grant")
    public Response<Void> grantManager(@Validated @RequestBody TenantManagerGrant managerGrant) {
        tenantService.grantManager(managerGrant);
        return Response.success();
    }


    /**
     * 创建账号并授予租户管理员
     */
    @PreAuthorize("@permits.hasPermit('sys:tenant:manager:create')")
    @PostMapping("/manager")
    public Response<Void> createManager(@Validated @RequestBody TenantManagerCreate managerCreate) {
        tenantService.createManager(managerCreate);
        return Response.success();
    }

    /**
     * 移除管理员
     */
    @PreAuthorize("@permits.hasPermit('sys:tenant:manager:remove')")
    @PatchMapping("/manager/remove")
    public Response<Void> removeManager(@Validated @RequestBody TenantManagerRemove managerRemove) {
        tenantService.removeManager(managerRemove);
        return Response.success();
    }

    /**
     * 租户管理员候选人
     */
    @PreAuthorize("@permits.hasPermit('sys:tenant:manager:create')")
    @GetMapping("/manager/users/options")
    public Response<List<TenantManagerVo>> managerCandidates(
            @RequestParam(name = "keyword") @NotBlank @Size(max = 64) String keyword) {
        return Response.success(tenantService.managerCandidates(keyword));
    }
}
