package com.cowave.hub.admin.controller.sys;

import com.cowave.hub.admin.domain.sys.entity.SysAlarmTemplate;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTemplateCreate;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTemplateUpdate;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmTemplateQuery;
import com.cowave.hub.admin.domain.sys.entity.vo.AlarmTemplateOptionVo;
import com.cowave.hub.admin.service.sys.SysAlarmTemplateService;
import com.cowave.zoo.http.client.response.Response;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 系统告警模板
 *
 * @author shanhuiming
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/alarm/template")
public class SysAlarmTemplateController {
    private final SysAlarmTemplateService alarmTemplateService;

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
    @PreAuthorize("@permits.hasPermit('sys:alarm:template:create')")
    @PostMapping
    public Response<Void> create(@Validated @RequestBody AlarmTemplateCreate templateCreate) {
        alarmTemplateService.create(templateCreate);
        return Response.success();
    }

    /**
     * 修改
     */
    @PreAuthorize("@permits.hasPermit('sys:alarm:template:edit')")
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

