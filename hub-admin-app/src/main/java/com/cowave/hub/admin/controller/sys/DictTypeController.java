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

import com.cowave.hub.admin.domain.sys.entity.SysDictType;
import com.cowave.hub.admin.domain.sys.entity.command.DictTypeCreate;
import com.cowave.hub.admin.domain.sys.entity.command.DictTypeUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.DictTypeStatusUpdate;
import com.cowave.hub.admin.domain.sys.entity.query.DictTypeQuery;
import com.cowave.hub.admin.service.sys.DictTypeService;
import com.cowave.zoo.http.client.response.Response;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.cowave.zoo.framework.access.operation.Operation;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.CREATE;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.DELETE;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.EDIT;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.STATUS;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM_DICT;

/**
 * 字典类型
 *
 * @order 14
 * @author shanhuiming
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/dict/type")
public class DictTypeController {
    private final DictTypeService dictTypeService;

    /**
     * 列表
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:dict:query')")
    @GetMapping
    public Response<Response.Page<SysDictType>> list(DictTypeQuery query,
                                                     @RequestParam(defaultValue = "1") long pageIndex,
                                                     @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(dictTypeService.list(query, pageIndex, pageSize));
    }

    /**
     * 新增
     */
    @Operation(module = SYSTEM, type = SYSTEM_DICT, action = CREATE, desc = "新增字典类型")
    @PreAuthorize("@permits.hasPermit('sys:dict:create')")
    @PostMapping
    public Response<Void> create(@Validated @RequestBody DictTypeCreate typeCreate) {
        dictTypeService.create(typeCreate);
        return Response.success();
    }

    /**
     * 修改
     */
    @Operation(module = SYSTEM, type = SYSTEM_DICT, action = EDIT, desc = "修改字典类型")
    @PreAuthorize("@permits.hasPermit('sys:dict:update')")
    @PatchMapping
    public Response<Void> update(@Validated @RequestBody DictTypeUpdate typeUpdate) {
        dictTypeService.update(typeUpdate);
        return Response.success();
    }

    /**
     * 修改状态
     */
    @Operation(module = SYSTEM, type = SYSTEM_DICT, action = STATUS, desc = "修改字典类型状态")
    @PreAuthorize("@permits.hasPermit('sys:dict:update')")
    @PatchMapping("/status")
    public Response<Void> updateStatus(@Validated @RequestBody DictTypeStatusUpdate statusUpdate) {
        dictTypeService.updateStatus(statusUpdate);
        return Response.success();
    }

    /**
     * 删除
     *
     * @param ids 类型id列表
     */
    @Operation(module = SYSTEM, type = SYSTEM_DICT, action = DELETE, desc = "删除字典类型")
    @PreAuthorize("@permits.hasPermit('sys:dict:delete')")
    @DeleteMapping("/{ids}")
    public Response<Void> delete(@PathVariable List<@Positive Integer> ids) {
        dictTypeService.delete(ids);
        return Response.success();
    }
}
