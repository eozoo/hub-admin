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
import com.cowave.hub.admin.domain.rbac.entity.command.AccountCreate;
import com.cowave.hub.admin.domain.rbac.entity.command.AccountPasswdUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.AccountStatusUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.AccountUpdate;
import com.cowave.hub.admin.domain.rbac.entity.vo.AccountVo;
import com.cowave.hub.admin.domain.rbac.entity.query.AccountQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.AccountExportVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.AccountImportVo;
import com.cowave.hub.admin.service.rbac.AccountService;
import com.cowave.zoo.framework.access.operation.Operation;
import com.cowave.zoo.framework.support.excel.write.ExcelIgnoreStyle;
import com.cowave.zoo.http.client.response.Response;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static com.cowave.hub.admin.domain.sys.enums.OpAction.*;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.*;

/**
 * 账号管理
 * @order 5
 * @author shanhuiming
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/account")
public class AccountController {
    private final AccountService accountService;

    /**
     * 列表
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:account:query')")
    @GetMapping
    public Response<Response.Page<AccountVo>> list(AccountQuery query,
                                                   @RequestParam(defaultValue = "1") long pageIndex,
                                                   @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(accountService.list(query, pageIndex, pageSize));
    }

    /**
     * 详情
     *
     * @param userId 用户id
     */
    @PreAuthorize("@permits.hasPermit('sys:account:query')")
    @GetMapping("/{userId}")
    public Response<AccountVo> info(@PathVariable Integer userId) {
        return Response.success(accountService.info(userId));
    }

    /**
     * 新增
     */
    @Operation(module = SYSTEM, type = SYSTEM_USER, action = CREATE, desc = "新增用户：#{#accountCreate.userName}")
    @PreAuthorize("@permits.hasPermit('sys:account:create')")
    @PostMapping
    public Response<Void> create(@Validated @RequestBody AccountCreate accountCreate) {
        accountService.create(accountCreate);
        return Response.success();
    }

    /**
     * 修改
     */
    @Operation(module = SYSTEM, type = SYSTEM_USER, action = EDIT, desc = "修改用户：#{#accountUpdate.userName}")
    @PreAuthorize("@permits.hasPermit('sys:account:update')")
    @PatchMapping
    public Response<Void> update(@Validated @RequestBody AccountUpdate accountUpdate) {
        accountService.update(accountUpdate);
        return Response.success();
    }

    /**
     * 修改状态
     */
    @Operation(module = SYSTEM, type = SYSTEM_USER, action = STATUS, desc = "修改账号状态")
    @PreAuthorize("@permits.hasPermit('sys:account:status')")
    @PatchMapping("/status")
    public Response<Void> updateStatus(@Validated @RequestBody AccountStatusUpdate statusUpdate) {
        accountService.updateStatus(statusUpdate);
        return Response.success();
    }

    /**
     * 修改密码
     */
    @Operation(module = SYSTEM, type = SYSTEM_USER, action = PASSWD, desc = "重置密码")
    @PreAuthorize("@permits.hasPermit('sys:account:passwd')")
    @PatchMapping("/passwd")
    public Response<Void> updatePasswd(@Validated @RequestBody AccountPasswdUpdate passwdUpdate) {
        accountService.updatePasswd(passwdUpdate);
        return Response.success();
    }

    /**
     * 注销
     *
     * @param userIds 用户id列表
     */
    @Operation(module = SYSTEM, type = SYSTEM_USER, action = DELETE, desc = "注销账号")
    @PreAuthorize("@permits.hasPermit('sys:account:delete')")
    @DeleteMapping("/{userIds}")
    public Response<Void> delete(@PathVariable List<Integer> userIds) {
        accountService.delete(userIds);
        return Response.success();
    }

    /**
     * 导入
     *
     * @param file Excel文件
     * @param updateSupport 是否覆盖已有账号的资料
     */
    @PreAuthorize("@permits.hasPermit('sys:account:import')")
    @PostMapping("/import")
    public Response<Void> importAccounts(@NotNull(message = "{admin.user.import.file.null}") MultipartFile file, boolean updateSupport) throws Exception {
        try (java.io.InputStream input = file.getInputStream()) {
            List<AccountImportVo> accounts = EasyExcel.read(input).head(AccountImportVo.class).sheet().doReadSync();
            accountService.importAccounts(accounts, updateSupport);
        }
        return Response.success();
    }

    /**
     * 导入模板
     */
    @PreAuthorize("@permits.hasPermit('sys:account:import')")
    @PostMapping("/export/template")
    public void exportTemplate(HttpServletResponse response) throws Exception {
        response.setHeader("Content-disposition", "attachment;filename=user-template.xlsx");
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        EasyExcel.write(response.getOutputStream(), AccountImportVo.class).sheet("用户")
                .registerWriteHandler(new ExcelIgnoreStyle()).doWrite(List.of());
    }

    /**
     * 导出
     */
    @PreAuthorize("@permits.hasPermit('sys:account:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, AccountQuery query) throws Exception {
        String fileName = URLEncoder.encode("账号管理", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        EasyExcel.write(response.getOutputStream(), AccountExportVo.class).sheet("账号管理")
                .registerWriteHandler(new ExcelIgnoreStyle()).doWrite(accountService.export(query));
    }

}
