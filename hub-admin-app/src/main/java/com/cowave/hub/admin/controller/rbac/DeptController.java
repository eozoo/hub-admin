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

import cn.hutool.core.lang.tree.Tree;
import com.alibaba.excel.EasyExcel;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptCreate;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptMemberAssign;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptMemberUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptPostAssign;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptUpdate;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptPostDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptUserDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserNameDto;
import com.cowave.hub.admin.domain.rbac.entity.query.DeptPostQuery;
import com.cowave.hub.admin.domain.rbac.entity.query.DeptQuery;
import com.cowave.hub.admin.domain.rbac.entity.query.DeptUserQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.DeptExportVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.DeptTreeVo;
import com.cowave.hub.admin.service.rbac.DeptService;
import com.cowave.zoo.framework.access.operation.Operation;
import com.cowave.zoo.framework.support.excel.write.ExcelIgnoreStyle;
import com.cowave.zoo.http.client.response.Response;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static com.cowave.hub.admin.domain.sys.enums.OpAction.*;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM_DEPT;

/**
 * 部门管理
 * @order 2
 * @author shanhuiming
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/dept")
public class DeptController {
    private final DeptService deptService;

    /**
     * 列表
     */
    @PreAuthorize("@permits.hasPermit('sys:dept:query')")
    @GetMapping
    public Response<Response.Page<DeptDto>> list(DeptQuery query) {
        return Response.page(deptService.list(query));
    }

    /**
     * 详情
     *
     * @param deptId 部门id
     */
    @PreAuthorize("@permits.hasPermit('sys:dept:query')")
    @GetMapping("/{deptId}")
    public Response<DeptDto> info(@PathVariable Integer deptId) {
        return Response.success(deptService.info(deptId));
    }

    /**
     * 新增
     */
    @Operation(module = SYSTEM, type = SYSTEM_DEPT, action = CREATE, desc = "新增部门：#{#deptCreate.deptName}")
    @PreAuthorize("@permits.hasPermit('sys:dept:create')")
    @PostMapping
    public Response<Void> create(@Validated @RequestBody DeptCreate deptCreate) {
        deptService.create(deptCreate);
        return Response.success();
    }

    /**
     * 删除
     *
     * @param deptIds 部门id列表
     */
    @Operation(module = SYSTEM, type = SYSTEM_DEPT, action = DELETE, desc = "删除部门")
    @PreAuthorize("@permits.hasPermit('sys:dept:delete')")
    @DeleteMapping("/{deptIds}")
    public Response<Void> delete(@PathVariable List<Integer> deptIds) {
        deptService.delete(deptIds);
        return Response.success();
    }

    /**
     * 修改
     */
    @Operation(module = SYSTEM, type = SYSTEM_DEPT, action = EDIT, desc = "修改部门")
    @PreAuthorize("@permits.hasPermit('sys:dept:update')")
    @PatchMapping
    public Response<Void> update(@Validated @RequestBody DeptUpdate deptUpdate) {
        deptService.update(deptUpdate);
        return Response.success();
    }

    /**
     * 导出
     */
    @PreAuthorize("@permits.hasPermit('sys:dept:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, DeptQuery query) throws IOException {
        response.setHeader("Content-disposition", "attachment;filename=departments.xlsx");
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        EasyExcel.write(response.getOutputStream(), DeptExportVo.class).sheet("部门")
                .registerWriteHandler(new ExcelIgnoreStyle()).doWrite(deptService.export(query));
    }

    /**
     * 组织架构
     *
     * @param deptId 部门id
     */
    @PreAuthorize("@permits.hasPermit('sys:dept:diagram')")
    @GetMapping("/diagram")
    public Response<List<Tree<Integer>>> queryDiagram(Integer deptId) {
        return Response.success(deptService.queryDiagram(deptId));
    }

    /**
     * 部门岗位树
     */
    @PreAuthorize("@permits.hasPermit('sys:dept:diagram')")
    @GetMapping("/diagram/post")
    public Response<List<Tree<String>>> queryPostDiagram() {
        return Response.success(List.of(deptService.queryPostDiagram()));
    }

    /**
     * 部门用户树
     */
    @PreAuthorize("@permits.hasPermit('sys:dept:diagram')")
    @GetMapping("/diagram/user")
    public Response<List<Tree<String>>> queryUserDiagram() {
        return Response.success(List.of(deptService.queryUserDiagram()));
    }

    /**
     * 添加部门岗位
     */
    @Operation(module = SYSTEM, type = SYSTEM_DEPT, action = GRANT, desc = "配置部门岗位")
    @PreAuthorize("@permits.hasPermit('sys:dept:positions:add')")
    @PostMapping("/posts")
    public Response<Void> addPosts(@Validated @RequestBody DeptPostAssign postAssign) {
        deptService.addPosts(postAssign);
        return Response.success();
    }

    /**
     * 移除部门岗位
     *
     * @param deptId 部门id
     * @param postIds 岗位id列表
     */
    @Operation(module = SYSTEM, type = SYSTEM_DEPT, action = GRANT, desc = "移除部门岗位")
    @PreAuthorize("@permits.hasPermit('sys:dept:positions:remove')")
    @DeleteMapping("/posts/{deptId}/{postIds}")
    public Response<Void> removePosts(@PathVariable Integer deptId, @PathVariable List<Integer> postIds) {
        deptService.removePosts(deptId, postIds);
        return Response.success();
    }

    /**
     * 已配置岗位
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:dept:positions:query')")
    @GetMapping("/posts/configured")
    public Response<Response.Page<DeptPostDto>> queryConfiguredPosts(@Validated DeptPostQuery query,
                                                                     @RequestParam(defaultValue = "1") long pageIndex,
                                                                     @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(deptService.queryConfiguredPosts(query, pageIndex, pageSize));
    }

    /**
     * 未配置岗位
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:dept:positions:query')")
    @GetMapping("/posts/unConfigured")
    public Response<Response.Page<DeptPostDto>> queryUnConfiguredPosts(@Validated DeptPostQuery query,
                                                                       @RequestParam(defaultValue = "1") long pageIndex,
                                                                       @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(deptService.queryUnConfiguredPosts(query, pageIndex, pageSize));
    }

    /**
     * 添加部门成员
     */
    @Operation(module = SYSTEM, type = SYSTEM_DEPT, action = GRANT, desc = "添加部门成员")
    @PreAuthorize("@permits.hasPermit('sys:dept:members:add')")
    @PostMapping("/members")
    public Response<Void> addMembers(@Validated @RequestBody DeptMemberAssign memberAssign) {
        deptService.addMembers(memberAssign);
        return Response.success();
    }

    /**
     * 修改部门负责人
     */
    @Operation(module = SYSTEM, type = SYSTEM_DEPT, action = EDIT, desc = "修改部门负责人")
    @PreAuthorize("@permits.hasPermit('sys:dept:members:update')")
    @PatchMapping("/members")
    public Response<Void> updateMember(@Validated @RequestBody DeptMemberUpdate memberUpdate) {
        deptService.updateMember(memberUpdate);
        return Response.success();
    }

    /**
     * 移除部门成员
     *
     * @param deptId 部门id
     * @param userIds 用户id列表
     */
    @Operation(module = SYSTEM, type = SYSTEM_DEPT, action = GRANT, desc = "移除部门成员")
    @PreAuthorize("@permits.hasPermit('sys:dept:members:remove')")
    @DeleteMapping("/members/{deptId}/{userIds}")
    public Response<Void> removeMembers(@PathVariable Integer deptId, @PathVariable List<Integer> userIds) {
        deptService.removeMembers(deptId, userIds);
        return Response.success();
    }

    /**
     * 已加入成员
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:dept:members:query')")
    @GetMapping("/members/joined")
    public Response<Response.Page<DeptUserDto>> queryJoinedMembers(@Validated DeptUserQuery query,
                                                                   @RequestParam(defaultValue = "1") long pageIndex,
                                                                   @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(deptService.queryJoinedMembers(query, pageIndex, pageSize));
    }

    /**
     * 未加入成员
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:dept:members:query')")
    @GetMapping("/members/unJoined")
    public Response<Response.Page<DeptUserDto>> queryUnJoinedMembers(@Validated DeptUserQuery query,
                                                                     @RequestParam(defaultValue = "1") long pageIndex,
                                                                     @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(deptService.queryUnJoinedMembers(query, pageIndex, pageSize));
    }

    /**
     * 部门流程候选人
     *
     * @param deptCode 部门编码
     */
    @GetMapping("/candidates/{deptCode}")
    public Response<List<UserNameDto>> queryCandidatesByCode(@PathVariable String deptCode) {
        return Response.success(deptService.queryCandidatesByCode(deptCode));
    }

    /**
     * 部门名称
     *
     * @param deptIds 部门id列表
     */
    @GetMapping("/name/{deptIds}")
    public Response<List<String>> queryNamesById(@PathVariable List<Integer> deptIds) {
        return Response.success(deptService.queryNamesById(deptIds));
    }

    /**
     * 部门选项
     */
    @GetMapping("/options")
    public Response<List<DeptTreeVo>> deptOptions() {
        return Response.success(deptService.deptOptions());
    }
}
