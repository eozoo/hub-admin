package com.cowave.hub.admin.controller.sys;

import com.alibaba.excel.EasyExcel;
import com.cowave.hub.admin.domain.sys.entity.SysOperation;
import com.cowave.hub.admin.domain.sys.entity.query.OperationQuery;
import com.cowave.hub.admin.domain.sys.entity.vo.OperationExportVo;
import com.cowave.hub.admin.service.sys.SysOperationService;
import com.cowave.zoo.framework.support.excel.write.ExcelIgnoreStyle;
import com.cowave.zoo.http.client.response.Response;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 操作日志
 *
 * @order 15
 * @author shanhuiming
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/oplog")
public class SysOperationController {
    private final SysOperationService operationService;

    /**
     * 列表
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('monitor:log:query')")
    @GetMapping
    public Response<Response.Page<SysOperation>> list(OperationQuery query,
                                                      @RequestParam(defaultValue = "1") long pageIndex,
                                                      @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(operationService.list(query, pageIndex, pageSize));
    }

    /**
     * 详情
     *
     * @param id 日志id
     */
    @PreAuthorize("@permits.hasPermit('monitor:log:query')")
    @GetMapping("/{id}")
    public Response<SysOperation> info(@PathVariable String id) {
        return Response.success(operationService.info(id));
    }

    /**
     * 删除
     *
     * @param ids 日志id列表
     */
    @PreAuthorize("@permits.hasPermit('monitor:log:delete')")
    @DeleteMapping("/{ids}")
    public Response<Void> delete(@PathVariable @NotEmpty(message = "{admin.operation.ids.null}") List<String> ids) {
        operationService.delete(ids);
        return Response.success();
    }

    /**
     * 清空
     */
    @PreAuthorize("@permits.hasPermit('monitor:log:clean')")
    @DeleteMapping("/clean")
    public Response<Void> clean() {
        operationService.clean();
        return Response.success();
    }

    /**
     * 导出
     */
    @PreAuthorize("@permits.hasPermit('monitor:log:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, OperationQuery query) throws IOException {
        String fileName = URLEncoder.encode("操作日志", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        EasyExcel.write(response.getOutputStream(), OperationExportVo.class).sheet("操作日志")
                .registerWriteHandler(new ExcelIgnoreStyle()).doWrite(operationService.export(query));
    }
}
