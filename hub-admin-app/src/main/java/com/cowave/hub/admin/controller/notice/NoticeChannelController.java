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

import com.alibaba.excel.EasyExcel;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeChannel;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTypeChannel;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeChannelPolicyUpdate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeChannelSave;
import com.cowave.hub.admin.domain.notice.entity.dto.NoticeMsgDto;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.service.notice.NoticeChannelService;
import com.cowave.zoo.http.client.response.Response;
import com.cowave.hub.admin.domain.notice.entity.vo.NoticeMessageExportVo;
import com.cowave.zoo.framework.support.excel.write.ExcelIgnoreStyle;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 消息渠道
 *
 * @order 25
 * @author shanhuiming
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/notice/channel")
public class NoticeChannelController {
    private final NoticeChannelService channelService;

    /**
     * 渠道配置列表
     *
     * @param typeId 类型id
     */
    @PreAuthorize("@permits.hasPermit('sys:notice:channel:query')")
    @GetMapping
    public Response<List<SysNoticeChannel>> list(@NotNull(message = "{admin.notice.type.id.null}") Long typeId) {
        return Response.success(channelService.list(typeId));
    }

    /**
     * 修改渠道配置
     */
    @PreAuthorize("@permits.hasPermit('sys:notice:channel:update')")
    @PatchMapping
    public Response<Void> update(@Validated @RequestBody NoticeChannelSave channelSave) {
        channelService.update(channelSave);
        return Response.success();
    }

    /**
     * 获取渠道策略
     *
     * @param typeId 类型id
     * @param channelType 渠道类型
     */
    @PreAuthorize("@permits.hasPermit('sys:notice:channel:query')")
    @GetMapping("/policy")
    public Response<SysNoticeTypeChannel> getPolicy(@NotNull(message = "{admin.notice.type.id.null}") Long typeId,
                                                    @NotNull(message = "{admin.notice.channel.type.null}") NoticeChannelType channelType) {
        return Response.success(channelService.getPolicy(typeId, channelType));
    }

    /**
     * 修改渠道策略
     */
    @PreAuthorize("@permits.hasPermit('sys:notice:channel:update')")
    @PatchMapping("/policy")
    public Response<Void> updatePolicy(@Validated @RequestBody NoticeChannelPolicyUpdate policyUpdate) {
        channelService.updatePolicy(policyUpdate);
        return Response.success();
    }

    /**
     * 渠道消息记录
     *
     * @param typeId 类型id
     * @param channelType 渠道类型
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @PreAuthorize("@permits.hasPermit('sys:notice:message:query')")
    @GetMapping("/message")
    public Response<Response.Page<NoticeMsgDto>> messageList(@NotNull(message = "{admin.notice.type.id.null}") Long typeId,
                                                             @NotNull(message = "{admin.notice.channel.type.null}") NoticeChannelType channelType,
                                                             @RequestParam(defaultValue = "1") long pageIndex,
                                                             @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(channelService.messageList(typeId, channelType, pageIndex, pageSize));
    }

    /**
     * 导出渠道消息记录
     *
     * @param typeId 类型id
     * @param channelType 渠道类型
     */
    @PreAuthorize("@permits.hasPermit('sys:notice:message:export')")
    @PostMapping("/message/export")
    public void messageExport(HttpServletResponse response,
                              @NotNull(message = "{admin.notice.type.id.null}") Long typeId,
                              @NotNull(message = "{admin.notice.channel.type.null}") NoticeChannelType channelType) throws IOException {
        List<NoticeMessageExportVo> messages = channelService.messageExport(typeId, channelType);
        // 系统渠道关注阅读情况，外部渠道关注发送和重试结果
        List<String> excludedFields = new ArrayList<>();
        if (channelType == NoticeChannelType.SYSTEM) {
            excludedFields.addAll(List.of("status", "retryStatus", "retryCount", "maxRetries",
                    "lastAttemptTime", "nextRetryTime", "errorMessage", "recipient"));
        } else {
            excludedFields.addAll(List.of("readStatus", "readTime"));
        }
        if (channelType == NoticeChannelType.SMS) {
            excludedFields.addAll(List.of("title", "content"));
        } else {
            excludedFields.add("contentParams");
        }
        String fileName = URLEncoder.encode("消息记录", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        EasyExcel.write(response.getOutputStream(), NoticeMessageExportVo.class)
                .excludeColumnFieldNames(excludedFields).sheet("消息记录")
                .registerWriteHandler(new ExcelIgnoreStyle()).doWrite(messages);
    }
}
