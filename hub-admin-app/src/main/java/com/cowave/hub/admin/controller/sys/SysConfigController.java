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

import com.alibaba.excel.EasyExcel;
import com.cowave.zoo.http.client.response.Response;
import com.cowave.zoo.framework.support.excel.write.ExcelIgnoreStyle;
import com.cowave.hub.admin.domain.sys.entity.SysConfig;
import com.cowave.hub.admin.domain.sys.entity.command.ConfigCreate;
import com.cowave.hub.admin.domain.sys.entity.command.ConfigUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.ConfigStatusUpdate;
import com.cowave.hub.admin.domain.sys.entity.vo.ConfigExportVo;
import com.cowave.hub.admin.domain.sys.entity.query.ConfigQuery;
import com.cowave.hub.admin.service.sys.SysConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 系统配置
 * @order 14
 * @author shanhuiming
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/config")
public class SysConfigController {

    private final SysConfigService configService;

    /**
     * 列表
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:config:query')")
    @GetMapping
    public Response<Response.Page<SysConfig>> list(ConfigQuery query,
                                                   @RequestParam(defaultValue = "1") long pageIndex,
                                                   @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(configService.list(query, pageIndex, pageSize));
    }

    /**
     * 详情
     *
     * @param configId 配置id
     */
    @PreAuthorize("@permits.hasPermit('sys:config:query')")
    @GetMapping("/{configId}")
    public Response<SysConfig> info(@PathVariable Integer configId) {
        return Response.success(configService.info(configId));
    }

    /**
     * 新增
     */
    @PreAuthorize("@permits.hasPermit('sys:config:create')")
    @PostMapping
    public Response<Void> create(@Validated @RequestBody ConfigCreate configCreate) {
        configService.create(configCreate);
        return Response.success();
    }

    /**
     * 删除
     *
     * @param configIds 配置id列表
     */
    @PreAuthorize("@permits.hasPermit('sys:config:delete')")
    @DeleteMapping("/{configIds}")
    public Response<Void> delete(@PathVariable List<Integer> configIds) {
        configService.delete(configIds);
        return Response.success();
    }

    /**
     * 修改
     */
    @PreAuthorize("@permits.hasPermit('sys:config:edit')")
    @PatchMapping
    public Response<Void> update(@Validated @RequestBody ConfigUpdate configUpdate) {
        configService.update(configUpdate);
        return Response.success();
    }

    /**
     * 修改状态
     */
    @PreAuthorize("@permits.hasPermit('sys:config:edit')")
    @PatchMapping("/status")
    public Response<Void> updateStatus(@Validated @RequestBody ConfigStatusUpdate statusUpdate) {
        configService.updateStatus(statusUpdate);
        return Response.success();
    }

    /**
     * 导出
     */
    @PreAuthorize("@permits.hasPermit('sys:config:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, ConfigQuery query) throws IOException {
        String fileName = URLEncoder.encode("系统参数", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        List<ConfigExportVo> configList = configService.export(query);
        EasyExcel.write(response.getOutputStream(), ConfigExportVo.class)
                .sheet("系统参数").registerWriteHandler(new ExcelIgnoreStyle()).doWrite(configList);
    }

    /**
     * 重置恢复
     */
    @PreAuthorize("@permits.hasPermit('sys:config:reset')")
    @GetMapping("/reset")
    public Response<Void> reset() {
        configService.reset();
        return Response.success();
    }

    /**
     * 获取配置
     *
     * @param configKey 配置键
     */
    @GetMapping("/value/{configKey}")
    public Response<Object> configValue(@PathVariable String configKey) {
        Object configValue = configService.queryConfigValue(configKey);
        return Response.success(configValue);
    }
}
