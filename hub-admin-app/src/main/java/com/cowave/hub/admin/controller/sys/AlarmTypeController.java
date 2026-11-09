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

import com.cowave.hub.admin.domain.sys.entity.command.AlarmTypeCreate;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTypeUpdate;
import com.cowave.hub.admin.domain.sys.entity.dto.AlarmTypeDto;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmTypeQuery;
import com.cowave.hub.admin.service.sys.AlarmTypeService;
import com.cowave.zoo.http.client.response.Response;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.cowave.zoo.framework.access.operation.Operation;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.CREATE;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.DELETE;
import static com.cowave.hub.admin.domain.sys.enums.OpAction.EDIT;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.MONITOR;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.MONITOR_ALARM;

/**
 * 告警类型
 *
 * @order 20
 * @author shanhuiming
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/alarm/type")
public class AlarmTypeController {
    private final AlarmTypeService alarmTypeService;

    /**
     * 列表
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:alarm:type:query')")
    @GetMapping
    public Response<Response.Page<AlarmTypeDto>> list(AlarmTypeQuery query,
                                                      @RequestParam(defaultValue = "1") long pageIndex,
                                                      @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(alarmTypeService.list(query, pageIndex, pageSize));
    }

    /**
     * 新增
     */
    @Operation(module = MONITOR, type = MONITOR_ALARM, action = CREATE, desc = "新增告警类型")
    @PreAuthorize("@permits.hasPermit('sys:alarm:type:create')")
    @PostMapping
    public Response<Void> create(@Validated @RequestBody AlarmTypeCreate typeCreate) {
        alarmTypeService.create(typeCreate);
        return Response.success();
    }

    /**
     * 修改
     */
    @Operation(module = MONITOR, type = MONITOR_ALARM, action = EDIT, desc = "修改告警类型")
    @PreAuthorize("@permits.hasPermit('sys:alarm:type:update')")
    @PatchMapping
    public Response<Void> update(@Validated @RequestBody AlarmTypeUpdate typeUpdate) {
        alarmTypeService.update(typeUpdate);
        return Response.success();
    }

    /**
     * 删除
     *
     * @param id 类型id
     */
    @Operation(module = MONITOR, type = MONITOR_ALARM, action = DELETE, desc = "删除告警类型")
    @PreAuthorize("@permits.hasPermit('sys:alarm:type:delete')")
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable @Positive Long id) {
        alarmTypeService.delete(id);
        return Response.success();
    }
}
