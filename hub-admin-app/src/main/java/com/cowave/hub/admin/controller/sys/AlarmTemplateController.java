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

import com.cowave.hub.admin.domain.sys.entity.SysAlarmTemplate;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTemplateCreate;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTemplateUpdate;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmTemplateQuery;
import com.cowave.hub.admin.domain.sys.entity.vo.AlarmTemplateOptionVo;
import com.cowave.hub.admin.service.sys.AlarmTemplateService;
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
import static com.cowave.hub.admin.domain.sys.enums.OpModule.MONITOR;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.MONITOR_ALARM;

/**
 * 告警模板
 *
 * @order 21
 * @author shanhuiming
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/alarm/template")
public class AlarmTemplateController {
    private final AlarmTemplateService alarmTemplateService;

    /**
     * 列表
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:alarm:template:query')")
    @GetMapping
    public Response<Response.Page<SysAlarmTemplate>> list(AlarmTemplateQuery query,
                                                          @RequestParam(defaultValue = "1") long pageIndex,
                                                          @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(alarmTemplateService.list(query, pageIndex, pageSize));
    }

    /**
     * 详情
     *
     * @param id 模板id
     */
    @PreAuthorize("@permits.hasPermit('sys:alarm:template:query')")
    @GetMapping("/{id}")
    public Response<SysAlarmTemplate> info(@PathVariable @Positive Long id) {
        return Response.success(alarmTemplateService.info(id));
    }

    /**
     * 新增
     */
    @Operation(module = MONITOR, type = MONITOR_ALARM, action = CREATE, desc = "新增告警模板")
    @PreAuthorize("@permits.hasPermit('sys:alarm:template:create')")
    @PostMapping
    public Response<Void> create(@Validated @RequestBody AlarmTemplateCreate templateCreate) {
        alarmTemplateService.create(templateCreate);
        return Response.success();
    }

    /**
     * 修改
     */
    @Operation(module = MONITOR, type = MONITOR_ALARM, action = EDIT, desc = "修改告警模板")
    @PreAuthorize("@permits.hasPermit('sys:alarm:template:update')")
    @PatchMapping
    public Response<Void> update(@Validated @RequestBody AlarmTemplateUpdate templateUpdate) {
        alarmTemplateService.update(templateUpdate);
        return Response.success();
    }

    /**
     * 删除
     *
     * @param id 模板id
     */
    @Operation(module = MONITOR, type = MONITOR_ALARM, action = DELETE, desc = "删除告警模板")
    @PreAuthorize("@permits.hasPermit('sys:alarm:template:delete')")
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable @Positive Long id) {
        alarmTemplateService.delete(id);
        return Response.success();
    }

    /**
     * 模板选项
     *
     * @param keyword 搜索关键词
     */
    @PreAuthorize("@permits.hasPermit('sys:alarm:type:query')")
    @GetMapping("/options")
    public Response<List<AlarmTemplateOptionVo>> options(String keyword) {
        return Response.success(alarmTemplateService.options(keyword));
    }

}

