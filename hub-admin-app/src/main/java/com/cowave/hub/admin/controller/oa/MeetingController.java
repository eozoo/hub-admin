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
package com.cowave.hub.admin.controller.oa;

import com.cowave.hub.admin.domain.oa.entity.command.MeetingCreate;
import com.cowave.hub.admin.domain.oa.entity.command.MeetingUpdate;
import com.cowave.hub.admin.domain.oa.entity.OAMeeting;
import com.cowave.hub.admin.domain.oa.entity.query.MeetingQuery;
import com.cowave.hub.admin.service.oa.MeetingService;
import com.cowave.zoo.http.client.response.Response;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 会议预约
 * @order 34
 * @author shanhuiming
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/flow/meeting")
public class MeetingController {
    private final MeetingService meetingService;

    /**
     * 列表
     */
    @GetMapping
    public Response<Response.Page<OAMeeting>> list(MeetingQuery query) {
        return Response.page(meetingService.list(query));
    }

    /**
     * 详情
     *
     * @param id 单据id
     */
    @GetMapping("/{id}")
    public Response<OAMeeting> info(@PathVariable String id) {
        return Response.success(meetingService.info(id));
    }

    /**
     * 新增
     */
    @PostMapping
    public Response<Void> add(@RequestBody MeetingCreate meetingCreate) {
        meetingService.add(meetingCreate);
        return Response.success();
    }

    /**
     * 修改
     */
    @PatchMapping
    public Response<Void> update(@RequestBody MeetingUpdate meetingUpdate) {
        meetingService.update(meetingUpdate);
        return Response.success();
    }

    /**
     * 删除
     *
     * @param ids 单据id集合
     */
    @DeleteMapping("/{ids}")
    public Response<Void> delete(@PathVariable String[] ids) {
        meetingService.delete(ids);
        return Response.success();
    }
}
