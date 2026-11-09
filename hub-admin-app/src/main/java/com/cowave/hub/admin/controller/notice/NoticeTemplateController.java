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

import com.cowave.hub.admin.domain.notice.entity.SysNoticeTemplate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeTemplateCreate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeTemplateUpdate;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.service.notice.NoticeTemplateService;
import com.cowave.zoo.http.client.response.Response;
import jakarta.validation.constraints.NotNull;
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
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM;
import static com.cowave.hub.admin.domain.sys.enums.OpModule.SYSTEM_NOTICE;

/**
 * 消息模板
 *
 * @order 24
 * @author shanhuiming
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/notice/template")
public class NoticeTemplateController {
    private final NoticeTemplateService templateService;

    /**
     * 列表
     *
     * @param typeId 类型id
     * @param channelType 渠道类型
     */
    @PreAuthorize("@permits.hasPermit('sys:notice:template:query')")
    @GetMapping
    public Response<List<SysNoticeTemplate>> list(@NotNull(message = "{admin.notice.type.id.null}") Long typeId,
                                                  @NotNull(message = "{admin.notice.channel.type.null}") NoticeChannelType channelType) {
        return Response.success(templateService.list(typeId, channelType));
    }

    /**
     * 新增
     */
    @Operation(module = SYSTEM, type = SYSTEM_NOTICE, action = CREATE, desc = "新增消息模板")
    @PreAuthorize("@permits.hasPermit('sys:notice:template:create')")
    @PostMapping
    public Response<Void> create(@Validated @RequestBody NoticeTemplateCreate templateCreate) {
        templateService.create(templateCreate);
        return Response.success();
    }

    /**
     * 修改
     */
    @Operation(module = SYSTEM, type = SYSTEM_NOTICE, action = EDIT, desc = "修改消息模板")
    @PreAuthorize("@permits.hasPermit('sys:notice:template:update')")
    @PatchMapping
    public Response<Void> update(@Validated @RequestBody NoticeTemplateUpdate templateUpdate) {
        templateService.update(templateUpdate);
        return Response.success();
    }

    /**
     * 删除
     *
     * @param id 模板id
     */
    @Operation(module = SYSTEM, type = SYSTEM_NOTICE, action = DELETE, desc = "删除消息模板")
    @PreAuthorize("@permits.hasPermit('sys:notice:template:delete')")
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable @Positive Long id) {
        templateService.delete(id);
        return Response.success();
    }
}
