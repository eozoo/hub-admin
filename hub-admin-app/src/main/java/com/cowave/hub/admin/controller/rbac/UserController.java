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

import com.alibaba.excel.EasyExcel;
import com.cowave.hub.admin.domain.rbac.entity.SysRole;
import com.cowave.hub.admin.domain.rbac.entity.command.UserMemberJoin;
import com.cowave.hub.admin.domain.rbac.entity.command.UserPostUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.UserRoleUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.UserStatusUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.UserUpdate;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserNameDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserDto;
import com.cowave.hub.admin.domain.rbac.entity.query.UserQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.UserDiagramVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.UserDirectoryVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.UserExportVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.UserInfoVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.UserReportingOptionsVo;
import com.cowave.hub.admin.service.rbac.UserService;
import com.cowave.zoo.framework.access.operation.Operation;
import com.cowave.zoo.framework.support.excel.write.ExcelIgnoreStyle;
import com.cowave.zoo.http.client.response.Response;

import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.cowave.hub.admin.domain.sys.enums.OpAction.*;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.*;

/**
 * 用户管理
 * @order 4
 * @author shanhuiming
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/user")
public class UserController {
    private final UserService userService;

    /**
     * 列表
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:user:query')")
    @GetMapping
    public Response<Response.Page<UserDto>> list(UserQuery query,
                                                 @RequestParam(defaultValue = "1") long pageIndex,
                                                 @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(userService.list(query, pageIndex, pageSize));
    }

    /**
     * 详情
     *
     * @param userId 用户id
     */
    @PreAuthorize("@permits.hasPermit('sys:user:query')")
    @GetMapping("/{userId}")
    public Response<UserInfoVo> info(@PathVariable Integer userId) {
        return Response.success(userService.info(userId));
    }

    /**
     * 修改
     */
    @Operation(module = SYSTEM, type = SYSTEM_USER, action = EDIT, desc = "修改租户成员资料")
    @PreAuthorize("@permits.hasPermit('sys:user:update')")
    @PatchMapping
    public Response<Void> update(@Validated @RequestBody UserUpdate userUpdate) {
        userService.update(userUpdate);
        return Response.success();
    }

    /**
     * 修改状态
     */
    @Operation(module = SYSTEM, type = SYSTEM_USER, action = STATUS, desc = "修改租户成员状态")
    @PreAuthorize("@permits.hasPermit('sys:user:status')")
    @PatchMapping("/status")
    public Response<Void> updateStatus(@Validated @RequestBody UserStatusUpdate statusUpdate) {
        userService.updateStatus(statusUpdate);
        return Response.success();
    }

    /**
     * 修改岗位
     */
    @Operation(module = SYSTEM, type = SYSTEM_USER, action = GRANT, desc = "修改成员部门岗位")
    @PreAuthorize("@permits.hasPermit('sys:user:update')")
    @PatchMapping("/post")
    public Response<Void> updatePost(@Validated @RequestBody UserPostUpdate postUpdate) {
        userService.updatePost(postUpdate);
        return Response.success();
    }

    /**
     * 修改角色授权
     */
    @Operation(module = SYSTEM, type = SYSTEM_USER, action = GRANT, desc = "修改角色授权")
    @PreAuthorize("@permits.hasPermit('sys:user:grant')")
    @PatchMapping("/role")
    public Response<Void> updateRole(@Validated @RequestBody UserRoleUpdate roleUpdate) {
        userService.updateRole(roleUpdate);
        return Response.success();
    }

    /**
     * 角色授权选项
     */
    @PreAuthorize("@permits.hasPermit('sys:user:grant')")
    @GetMapping("/role/options")
    public Response<List<SysRole>> roleOptions() {
        return Response.success(userService.roleOptions());
    }

    /**
     * 汇报对象选项
     */
    @PreAuthorize("@permits.hasPermit('sys:user:update')")
    @GetMapping("/reporting/options")
    public Response<UserReportingOptionsVo> reportingOptions() {
        return Response.success(userService.reportingOptions());
    }

    /**
     * 加入成员
     */
    @Operation(module = SYSTEM, type = SYSTEM_USER, action = GRANT, desc = "邀请租户成员")
    @PreAuthorize("@permits.hasPermit('sys:user:create')")
    @PostMapping("/member")
    public Response<Void> joinMember(@Validated @RequestBody UserMemberJoin memberJoin) {
        userService.joinMember(memberJoin);
        return Response.success();
    }

    /**
     * 移除成员
     *
     * @param userIds 用户id列表
     */
    @Operation(module = SYSTEM, type = SYSTEM_USER, action = GRANT, desc = "移出租户成员")
    @PreAuthorize("@permits.hasPermit('sys:user:delete')")
    @DeleteMapping("/member/{userIds}")
    public Response<Void> removeMember(@PathVariable List<Integer> userIds) {
        userService.removeMember(userIds);
        return Response.success();
    }

    /**
     * 成员选项（未加入）
     *
     * @param keyword 名称或账号关键词
     */
    @PreAuthorize("@permits.hasPermit('sys:user:create')")
    @GetMapping("/member/options")
    public Response<List<UserNameDto>> memberOptions(String keyword) {
        return Response.success(userService.memberOptions(keyword));
    }

    /**
     * 组织架构
     */
    @PreAuthorize("@permits.hasPermit('sys:user:diagram')")
    @GetMapping("/diagram")
    public Response<UserDiagramVo> queryDiagram() {
        return Response.success(userService.queryDiagram());
    }

    /**
     * 导出
     */
    @PreAuthorize("@permits.hasPermit('sys:user:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, UserQuery query) throws Exception {
        response.setHeader("Content-disposition", "attachment;filename=users.xlsx");
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        EasyExcel.write(response.getOutputStream(), UserExportVo.class).sheet("用户")
                .registerWriteHandler(new ExcelIgnoreStyle()).doWrite(userService.export(query));
    }

    /**
     * 通讯录
     */
    @GetMapping("/directory")
    public Response<List<UserDirectoryVo>> directory() {
        return Response.success(userService.directory());
    }
}
