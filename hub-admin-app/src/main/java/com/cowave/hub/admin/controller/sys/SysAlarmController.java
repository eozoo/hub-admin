package com.cowave.hub.admin.controller.sys;

import com.alibaba.excel.EasyExcel;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmHandle;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmQuery;
import com.cowave.hub.admin.domain.sys.entity.pto.AlarmPto;
import com.cowave.hub.admin.domain.sys.entity.vo.AlarmInfoVo;
import com.cowave.hub.admin.domain.sys.entity.vo.AlarmExportVo;
import com.cowave.hub.admin.service.sys.SysAlarmService;
import com.cowave.zoo.http.client.response.Response;
import com.cowave.zoo.framework.support.excel.write.ExcelIgnoreStyle;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;

/**
 * 系统告警
 *
 * @order 16
 * @author shanhuiming
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/alarm")
public class SysAlarmController {

    private final SysAlarmService alarmService;

    /**
     * 列表
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:alarm:query')")
    @GetMapping
    public Response<Response.Page<AlarmPto>> list(AlarmQuery query,
                                                  @RequestParam(defaultValue = "1") long pageIndex,
                                                  @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(alarmService.list(query, pageIndex, pageSize));
    }

    /**
     * 详情
     *
     * @param id 告警id
     */
    @PreAuthorize("@permits.hasPermit('sys:alarm:query')")
    @GetMapping("/{id}")
    public Response<AlarmInfoVo> info(@PathVariable @Positive Long id) {
        return Response.success(alarmService.info(id));
    }

    /**
     * 删除
     *
     * @param ids 告警id列表
     */
    @PreAuthorize("@permits.hasPermit('sys:alarm:delete')")
    @DeleteMapping("/{ids}")
    public Response<Void> delete(@PathVariable @NotEmpty List<@Positive Long> ids) {
        alarmService.delete(ids);
        return Response.success();
    }

    /**
     * 导出
     */
    @PreAuthorize("@permits.hasPermit('sys:alarm:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, AlarmQuery query) throws IOException {
        String fileName = URLEncoder.encode("系统告警", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        EasyExcel.write(response.getOutputStream(), AlarmExportVo.class)
                .sheet("系统告警").registerWriteHandler(new ExcelIgnoreStyle()).doWrite(alarmService.export(query));
    }

    /**
     * 处理
     */
    @PreAuthorize("@permits.hasPermit('sys:alarm:handle')")
    @PostMapping("/handle")
    public Response<Void> handle(@Validated @RequestBody AlarmHandle alarmHandle) {
        alarmService.handle(alarmHandle);
        return Response.success();
    }
}
