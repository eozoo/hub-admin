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

/**
 * 消息类型
 *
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
    @PreAuthorize("@permits.hasPermit('sys:notice:type:create')")
    @PostMapping
    public Response<Void> create(@Validated @RequestBody NoticeTypeCreate typeCreate) {
        typeService.create(typeCreate);
        return Response.success();
    }

    /**
     * 修改
     */
    @PreAuthorize("@permits.hasPermit('sys:notice:type:edit')")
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
    @PreAuthorize("@permits.hasPermit('sys:notice:type:delete')")
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable @Positive Long id) {
        typeService.delete(id);
        return Response.success();
    }

}
