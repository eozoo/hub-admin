package com.cowave.hub.admin.controller.sys;

import com.cowave.hub.admin.domain.sys.entity.SysDictType;
import com.cowave.hub.admin.domain.sys.entity.command.DictTypeCreate;
import com.cowave.hub.admin.domain.sys.entity.command.DictTypeUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.DictTypeStatusUpdate;
import com.cowave.hub.admin.domain.sys.entity.query.DictTypeQuery;
import com.cowave.hub.admin.service.sys.SysDictTypeService;
import com.cowave.zoo.http.client.response.Response;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 字典类型
 *
 * @author shanhuiming
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/dict/type")
public class SysDictTypeController {
    private final SysDictTypeService dictTypeService;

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
    @PreAuthorize("@permits.hasPermit('sys:dict:create')")
    @PostMapping
    public Response<Void> create(@Validated @RequestBody DictTypeCreate typeCreate) {
        dictTypeService.create(typeCreate);
        return Response.success();
    }

    /**
     * 修改
     */
    @PreAuthorize("@permits.hasPermit('sys:dict:edit')")
    @PatchMapping
    public Response<Void> update(@Validated @RequestBody DictTypeUpdate typeUpdate) {
        dictTypeService.update(typeUpdate);
        return Response.success();
    }

    /**
     * 修改状态
     */
    @PreAuthorize("@permits.hasPermit('sys:dict:edit')")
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
    @PreAuthorize("@permits.hasPermit('sys:dict:delete')")
    @DeleteMapping("/{ids}")
    public Response<Void> delete(@PathVariable List<@Positive Integer> ids) {
        dictTypeService.delete(ids);
        return Response.success();
    }
}
