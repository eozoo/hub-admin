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

import com.cowave.hub.admin.domain.oa.entity.OALeave;
import com.cowave.hub.admin.domain.oa.entity.command.LeaveSubmit;
import com.cowave.hub.admin.service.oa.LeaveService;
import com.cowave.hub.flow.rpc.proto.entity.business.FlowBusinessState;
import com.cowave.zoo.http.client.response.Response;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 请假申请
 *
 * @order 33
 * @author shanhuiming
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/flow/leave")
public class LeaveController {
    private final LeaveService leaveService;

    /**
     * 列表
     *
     * @param pageIndex 页码，默认1
     * @param pageSize 每页条数，默认10
     */
    @GetMapping
    public Response<Response.Page<OALeave>> list(@RequestParam(defaultValue = "1") long pageIndex,
                                                 @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(leaveService.list(pageIndex, pageSize));
    }

    /**
     * 提交
     */
    @PostMapping
    public Response<String> submit(@Valid @RequestBody LeaveSubmit submit) {
        return Response.success(leaveService.submit(submit));
    }

    /**
     * 详情
     *
     * @param id 请假申请id
     */
    @GetMapping("/{id}")
    public Response<OALeave> info(@PathVariable String id) {
        return Response.success(leaveService.info(id));
    }

    /**
     * 流程详情
     *
     * @param id 请假申请id
     */
    @GetMapping("/{id}/process")
    public Response<FlowBusinessState> process(@PathVariable String id) {
        return Response.success(leaveService.process(id));
    }

    /**
     * 审批
     *
     * @param id 请假申请id
     * @param taskId 待办任务id
     * @param approved 是否同意
     */
    @PatchMapping("/{id}/task/{taskId}")
    public Response<Void> decide(@PathVariable String id, @PathVariable String taskId,
                                 @NotNull(message = "{admin.flow.leave.decision.required}") Boolean approved) {
        leaveService.decide(id, taskId, approved);
        return Response.success();
    }

    /**
     * 撤回
     *
     * @param id 请假申请id
     */
    @PatchMapping("/{id}/withdraw")
    public Response<Void> withdraw(@PathVariable String id) {
        leaveService.withdraw(id);
        return Response.success();
    }
}
