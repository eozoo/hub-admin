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
package com.cowave.hub.admin.controller.sys;

import com.alibaba.excel.EasyExcel;
import com.cowave.hub.admin.domain.sys.entity.command.DictCreate;
import com.cowave.hub.admin.domain.sys.entity.command.DictUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.DictStatusUpdate;
import com.cowave.hub.admin.domain.sys.entity.query.DictQuery;
import com.cowave.hub.admin.domain.sys.entity.dto.DictDto;
import com.cowave.hub.admin.domain.sys.entity.vo.DictExportVo;
import com.cowave.hub.admin.domain.sys.entity.vo.DictValueVo;
import com.cowave.hub.admin.service.sys.DictService;
import com.cowave.zoo.http.client.response.Response;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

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
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM_DICT;

/**
 * 字典管理
 * @order 15
 * @author shanhuiming
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/dict")
public class DictController {
    private final DictService dictService;

    /**
     * 列表
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:dict:query')")
    @GetMapping
    public Response<Response.Page<DictDto>> list(DictQuery query,
                                                @RequestParam(defaultValue = "1") long pageIndex,
                                                @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(dictService.list(query, pageIndex, pageSize));
    }

    /**
     * 详情
     *
     * @param dictId 字典id
     */
    @PreAuthorize("@permits.hasPermit('sys:dict:query')")
    @GetMapping("/{dictId}")
    public Response<DictDto> info(@PathVariable @Positive Long dictId) {
        return Response.success(dictService.info(dictId));
    }

    /**
     * 新增
     */
    @Operation(module = SYSTEM, type = SYSTEM_DICT, action = CREATE, desc = "新增字典项")
    @PreAuthorize("@permits.hasPermit('sys:dict:create')")
    @PostMapping
    public Response<Void> create(@Validated @RequestBody DictCreate dictCreate) {
        dictService.create(dictCreate);
        return Response.success();
    }

    /**
     * 修改
     */
    @Operation(module = SYSTEM, type = SYSTEM_DICT, action = EDIT, desc = "修改字典项")
    @PreAuthorize("@permits.hasPermit('sys:dict:update')")
    @PatchMapping
    public Response<Void> update(@Validated @RequestBody DictUpdate dictUpdate) {
        dictService.update(dictUpdate);
        return Response.success();
    }

    /**
     * 删除
     *
     * @param dictIds 字典id列表
     */
    @Operation(module = SYSTEM, type = SYSTEM_DICT, action = DELETE, desc = "删除字典项")
    @PreAuthorize("@permits.hasPermit('sys:dict:delete')")
    @DeleteMapping("/{dictIds}")
    public Response<Void> delete(@PathVariable List<@Positive Long> dictIds) {
        dictService.delete(dictIds);
        return Response.success();
    }

    /**
     * 修改状态
     */
    @Operation(module = SYSTEM, type = SYSTEM_DICT, action = STATUS, desc = "修改字典项状态")
    @PreAuthorize("@permits.hasPermit('sys:dict:update')")
    @PatchMapping("/status")
    public Response<Void> updateStatus(@Validated @RequestBody DictStatusUpdate statusUpdate) {
        dictService.updateStatus(statusUpdate);
        return Response.success();
    }

    /**
     * 导出
     */
    @PreAuthorize("@permits.hasPermit('sys:dict:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, DictQuery query) throws IOException {
        String fileName = URLEncoder.encode("字典数据", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        EasyExcel.write(response.getOutputStream(), DictExportVo.class)
                .sheet("字典数据").doWrite(dictService.export(query));
    }

    /**
     * 按类型编码获取
     *
     * @param typeCode 类型编码
     */
    @GetMapping("/type/{typeCode}")
    public Response<List<DictValueVo>> listByType(@PathVariable String typeCode) {
        return Response.success(dictService.listByType(typeCode));
    }

    /**
     * 按字典编码获取
     *
     * @param typeCode 类型编码
     * @param dictCode 字典编码
     */
    @GetMapping("/code/{typeCode}/{dictCode}")
    public Response<DictValueVo> getByCode(@PathVariable String typeCode, @PathVariable String dictCode) {
        return Response.success(dictService.getByCode(typeCode, dictCode));
    }
}
