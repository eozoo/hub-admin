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

import com.cowave.hub.admin.domain.rbac.entity.dto.PostNameDto;
import cn.hutool.core.lang.tree.Tree;
import com.alibaba.excel.EasyExcel;
import com.cowave.zoo.http.client.response.Response;
import com.cowave.zoo.framework.access.operation.Operation;
import com.cowave.zoo.framework.support.excel.write.ExcelIgnoreStyle;
import com.cowave.hub.admin.domain.rbac.entity.command.PostCreate;
import com.cowave.hub.admin.domain.rbac.entity.dto.PostDto;
import com.cowave.hub.admin.domain.rbac.entity.vo.PostExportVo;
import com.cowave.hub.admin.domain.rbac.entity.command.PostUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.PostStatusUpdate;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserNameDto;
import com.cowave.hub.admin.domain.rbac.entity.query.PostQuery;
import com.cowave.hub.admin.service.rbac.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import jakarta.validation.constraints.NotNull;

import static com.cowave.hub.admin.domain.sys.enums.OpAction.*;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM_POST;

/**
 * 岗位管理
 * @order 3
 * @author shanhuiming
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/post")
public class PostController {
    private final PostService postService;

    /**
     * 列表
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:post:query')")
    @GetMapping
    public Response<Response.Page<PostDto>> list(PostQuery query,
                                                 @RequestParam(defaultValue = "1") long pageIndex,
                                                 @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(postService.list(query, pageIndex, pageSize));
    }

    /**
     * 详情
     *
     * @param postId 岗位id
     */
    @PreAuthorize("@permits.hasPermit('sys:post:query')")
    @GetMapping("/{postId}")
    public Response<PostDto> info(@PathVariable Integer postId) {
        return Response.success(postService.info(postId));
    }

    /**
     * 新增
     */
    @Operation(module = SYSTEM, type = SYSTEM_POST, action = CREATE, desc = "新增岗位：#{#postCreate.postName}")
    @PreAuthorize("@permits.hasPermit('sys:post:create')")
    @PostMapping
    public Response<Void> create(@Validated @RequestBody PostCreate postCreate) {
        postService.create(postCreate);
        return Response.success();
    }

    /**
     * 删除
     *
     * @param postIds 岗位id列表
     */
    @Operation(module = SYSTEM, type = SYSTEM_POST, action = DELETE, desc = "删除岗位")
    @PreAuthorize("@permits.hasPermit('sys:post:delete')")
    @DeleteMapping("/{postIds}")
    public Response<Void> delete(@PathVariable List<Integer> postIds) {
        postService.delete(postIds);
        return Response.success();
    }

    /**
     * 修改
     */
    @Operation(module = SYSTEM, type = SYSTEM_POST, action = EDIT, desc = "修改岗位：#{#postUpdate.postName}")
    @PreAuthorize("@permits.hasPermit('sys:post:update')")
    @PatchMapping
    public Response<Void> update(@Validated @RequestBody PostUpdate postUpdate) {
        postService.update(postUpdate);
        return Response.success();
    }

    /**
     * 修改状态
     */
    @Operation(module = SYSTEM, type = SYSTEM_POST, action = STATUS, desc = "修改岗位状态")
    @PreAuthorize("@permits.hasPermit('sys:post:update')")
    @PatchMapping("/status")
    public Response<Void> updateStatus(@Validated @RequestBody PostStatusUpdate statusUpdate) {
        postService.updateStatus(statusUpdate);
        return Response.success();
    }

    /**
     * 导出
     */
    @PreAuthorize("@permits.hasPermit('sys:post:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, PostQuery query) throws IOException {
        String fileName = URLEncoder.encode("岗位数据", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        List<PostExportVo> postList = postService.export(query);
        EasyExcel.write(response.getOutputStream(), PostExportVo.class)
                .sheet("岗位").registerWriteHandler(new ExcelIgnoreStyle()).doWrite(postList);
    }

    /**
     * 岗位树
     */
    @PreAuthorize("@permits.hasPermit('sys:post:query') || @permits.hasPermit('sys:post:create') || @permits.hasPermit('sys:post:update')")
    @GetMapping("/tree")
    public Response<Tree<Integer>> tree() {
        return Response.success(postService.tree());
    }

    /**
     * 岗位组织架构
     */
    @PreAuthorize("@permits.hasPermit('sys:post:diagram')")
    @GetMapping("/diagram")
    public Response<Tree<Integer>> getDiagram() {
        return Response.success(postService.getDiagram());
    }

    /**
     * 岗位选项
     *
     * @param deptId 部门id
     */
    @PreAuthorize("@permits.hasPermit('sys:user:update') || @permits.hasPermit('sys:dept:members:add')")
    @GetMapping("/options")
    public Response<List<PostNameDto>> queryPostOptions(@NotNull(message = "{admin.dept.id.null}") Integer deptId) {
        return Response.success(postService.queryPostOptions(deptId));
    }

    /**
     * 岗位流程候选人
     *
     * @param postCode 岗位编码
     */
    @GetMapping("/candidates/{postCode}")
    public Response<List<UserNameDto>> getCandidatesByCode(@PathVariable String postCode) {
        return Response.success(postService.getCandidatesByCode(postCode));
    }

    /**
     * 岗位名称
     *
     * @param postId 岗位id
     */
    @GetMapping("/name/{postId}")
    public Response<String> getNameById(@PathVariable Integer postId) {
        return Response.success(postService.getNameById(postId));
    }

    /**
     * 部门岗位名称
     *
     * @param deptPosts 部门id-岗位id组合列表
     */
    @GetMapping("/dept/name/{deptPosts}")
    public Response<List<String>> getNameOfDeptPost(@PathVariable List<String> deptPosts) {
        return Response.success(postService.getNameOfDeptPost(deptPosts));
    }
}
