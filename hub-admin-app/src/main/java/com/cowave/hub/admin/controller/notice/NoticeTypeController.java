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
package com.cowave.hub.admin.controller.notice;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeTypeCreate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeTypeUpdate;
import com.cowave.hub.admin.service.notice.NoticeTypeService;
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
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM_NOTICE;

/**
 * 消息类型
 *
 * @order 23
 * @author shanhuiming
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/notice/type")
public class NoticeTypeController {
    private final NoticeTypeService typeService;

    /**
     * 列表
     *
     * @param keyword 类型名称或编码
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:notice:type:query')")
    @GetMapping
    public Response<Response.Page<SysNoticeType>> list(String keyword,
                                                       @RequestParam(defaultValue = "1") long pageIndex,
                                                       @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(typeService.list(keyword, pageIndex, pageSize));
    }

    /**
     * 新增
     */
    @Operation(module = SYSTEM, type = SYSTEM_NOTICE, action = CREATE, desc = "新增消息类型")
    @PreAuthorize("@permits.hasPermit('sys:notice:type:create')")
    @PostMapping
    public Response<Void> create(@Validated @RequestBody NoticeTypeCreate typeCreate) {
        typeService.create(typeCreate);
        return Response.success();
    }

    /**
     * 修改
     */
    @Operation(module = SYSTEM, type = SYSTEM_NOTICE, action = EDIT, desc = "修改消息类型")
    @PreAuthorize("@permits.hasPermit('sys:notice:type:update')")
    @PatchMapping
    public Response<Void> update(@Validated @RequestBody NoticeTypeUpdate typeUpdate) {
        typeService.update(typeUpdate);
        return Response.success();
    }

    /**
     * 删除
     *
     * @param id 类型id
     */
    @Operation(module = SYSTEM, type = SYSTEM_NOTICE, action = DELETE, desc = "删除消息类型")
    @PreAuthorize("@permits.hasPermit('sys:notice:type:delete')")
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable @Positive Long id) {
        typeService.delete(id);
        return Response.success();
    }

}
