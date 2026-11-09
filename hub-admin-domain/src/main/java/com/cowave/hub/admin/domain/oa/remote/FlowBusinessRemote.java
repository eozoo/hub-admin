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
package com.cowave.hub.admin.domain.oa.remote;

import com.cowave.hub.flow.rpc.proto.entity.business.FlowBusinessState;

import java.util.Map;

/**
 * 业务流程远程操作
 *
 * @author shanhuiming
 */
public interface FlowBusinessRemote {

    /**
     * 发起
     */
    FlowBusinessState start(Integer tenantId, String id, String definition, String applicant, Map<String, Object> variables);

    /**
     * 详情
     */
    FlowBusinessState info(Integer tenantId, String id);

    /**
     * 审批
     */
    FlowBusinessState next(Integer tenantId, String id, String taskId, String actor, boolean approved);

    /**
     * 撤回
     */
    FlowBusinessState revert(Integer tenantId, String id, String actor);

    /**
     * 是否为流程的任务参与者
     */
    boolean participant(Integer tenantId, String id, String userAccount);

    /**
     * 同步流程，按需发起或撤回
     */
    FlowBusinessState syncProcess(Integer tenantId, String id, String definition, String applicant,
                                  Map<String, Object> variables, String processId, boolean revertRequested);

    /**
     * 将流程状态转换为 OA 单据的流程状态
     */
    static int toProcessStatus(String status) {
        return switch (status) {
            case "APPROVING", "SUSPENDED" -> 1;
            case "APPROVED" -> 2;
            case "REJECTED" -> 3;
            case "WITHDRAWN" -> 4;
            case "TERMINATED" -> 5;
            default -> throw new IllegalArgumentException("Unknown flow status: " + status);
        };
    }
}
