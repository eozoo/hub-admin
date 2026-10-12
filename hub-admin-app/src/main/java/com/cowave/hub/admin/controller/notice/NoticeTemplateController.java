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

/**
 * 消息模板
 *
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
    @PreAuthorize("@permits.hasPermit('sys:notice:template:create')")
    @PostMapping
    public Response<Void> create(@Validated @RequestBody NoticeTemplateCreate templateCreate) {
        templateService.create(templateCreate);
        return Response.success();
    }

    /**
     * 修改
     */
    @PreAuthorize("@permits.hasPermit('sys:notice:template:edit')")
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
    @PreAuthorize("@permits.hasPermit('sys:notice:template:delete')")
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable @Positive Long id) {
        templateService.delete(id);
        return Response.success();
    }
}
