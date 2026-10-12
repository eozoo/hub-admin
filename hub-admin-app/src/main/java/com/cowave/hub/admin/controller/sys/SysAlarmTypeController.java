package com.cowave.hub.admin.controller.sys;

import com.cowave.hub.admin.domain.sys.entity.command.AlarmTypeCreate;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTypeUpdate;
import com.cowave.hub.admin.domain.sys.entity.pto.AlarmTypePto;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmTypeQuery;
import com.cowave.hub.admin.service.sys.SysAlarmTypeService;
import com.cowave.zoo.http.client.response.Response;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 系统告警类型
 *
 * @order 17
 * @author shanhuiming
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/alarm/type")
public class SysAlarmTypeController {

    private final SysAlarmTypeService alarmTypeService;

    /**
     * 列表
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:alarm:type:query')")
    @GetMapping
    public Response<Response.Page<AlarmTypePto>> list(AlarmTypeQuery query,
                                                      @RequestParam(defaultValue = "1") long pageIndex,
                                                      @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(alarmTypeService.list(query, pageIndex, pageSize));
    }

    /**
     * 新增
     */
    @PreAuthorize("@permits.hasPermit('sys:alarm:type:create')")
    @PostMapping
    public Response<Void> create(@Validated @RequestBody AlarmTypeCreate typeCreate) {
        alarmTypeService.create(typeCreate);
        return Response.success();
    }

    /**
     * 修改
     */
    @PreAuthorize("@permits.hasPermit('sys:alarm:type:edit')")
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
    @PreAuthorize("@permits.hasPermit('sys:alarm:type:delete')")
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable @Positive Long id) {
        alarmTypeService.delete(id);
        return Response.success();
    }
}
