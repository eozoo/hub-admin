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

import com.cowave.hub.admin.domain.notice.entity.SysNotice;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeMsg;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeCommentSwitch;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeCreate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeUpdate;
import com.cowave.hub.admin.domain.notice.entity.query.NoticeQuery;
import com.cowave.hub.admin.domain.notice.entity.vo.NoticeVo;
import com.cowave.hub.admin.service.notice.NoticeService;
import com.cowave.zoo.http.client.response.Response;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 消息通知
 *
 * @order 26
 * @author shanhuiming
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/notice")
public class NoticeController {
    private final NoticeService noticeService;

    /**
     * 列表
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @GetMapping
    public Response<Response.Page<SysNotice>> list(NoticeQuery query,
                                                   @RequestParam(defaultValue = "1") long pageIndex,
                                                   @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(noticeService.list(query, pageIndex, pageSize));
    }

    /**
     * 详情
     *
     * @param id 消息id
     */
    @GetMapping("/{id}")
    public Response<NoticeVo> info(@PathVariable Long id) {
        return Response.success(noticeService.info(id));
    }

    /**
     * 新增
     */
    @PostMapping
    public Response<Long> add(@Validated @RequestBody NoticeCreate noticeCreate) {
        return Response.success(noticeService.add(noticeCreate));
    }

    /**
     * 删除
     *
     * @param ids 消息id列表
     */
    @DeleteMapping("/{ids}")
    public Response<Void> delete(@PathVariable List<Long> ids) {
        noticeService.delete(ids);
        return Response.success();
    }

    /**
     * 修改
     */
    @PatchMapping
    public Response<Void> update(@Validated @RequestBody NoticeUpdate noticeUpdate) {
        noticeService.update(noticeUpdate);
        return Response.success();
    }

    /**
     * 发布
     *
     * @param id 消息id
     */
    @PatchMapping("/publish/{id}")
    public Response<Void> publish(@PathVariable Long id) {
        noticeService.publish(id);
        return Response.success();
    }

    /**
     * 已读情况
     *
     * @param noticeId 消息id
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @GetMapping("/readers")
    public Response<Response.Page<SysNoticeMsg>> readers(@NotNull(message = "{admin.notice.id.null}") Long noticeId,
                                                         @RequestParam(defaultValue = "1") long pageIndex,
                                                         @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(noticeService.readers(noticeId, pageIndex, pageSize));
    }

    /**
     * 互动开关
     */
    @PatchMapping("/interaction")
    public Response<Void> updateInteraction(@Validated @RequestBody NoticeCommentSwitch commentSwitch) {
        noticeService.updateInteraction(commentSwitch);
        return Response.success();
    }
}
