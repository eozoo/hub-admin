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
package com.cowave.hub.admin.infra.oa.remote;

import com.cowave.hub.flow.rpc.proto.entity.business.FlowBusinessState;
import com.cowave.hub.admin.domain.oa.remote.FlowBusinessRemote;
import com.cowave.hub.flow.rpc.FlowBusinessClient;
import com.cowave.hub.flow.rpc.proto.entity.business.command.FlowNextRequest;
import com.cowave.hub.flow.rpc.proto.entity.business.command.FlowRevertRequest;
import com.cowave.hub.flow.rpc.proto.entity.business.command.FlowStartRequest;
import com.cowave.zoo.http.client.asserts.HttpHintException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.cowave.zoo.http.client.constants.HttpCode.CONFLICT;

/**
 * @author shanhuiming
 */
@Component
public class FlowBusinessRemoteImpl implements FlowBusinessRemote {
    private final FlowBusinessClient flowBusinessClient;
    private final String source;

    public FlowBusinessRemoteImpl(FlowBusinessClient flowBusinessClient, @Value("${spring.application.name}") String source) {
        this.flowBusinessClient = flowBusinessClient;
        this.source = source;
    }

    @Override
    public FlowBusinessState start(Integer tenantId, String id, String definition, String applicant, Map<String, Object> variables) {
        FlowStartRequest request = new FlowStartRequest(source, tenantId, id, definition, applicant, variables);
        return flowBusinessClient.start(request);
    }

    @Override
    public FlowBusinessState info(Integer tenantId, String id) {
        return flowBusinessClient.info(source, tenantId, id);
    }

    @Override
    public FlowBusinessState next(Integer tenantId, String id, String taskId, String actor, boolean approved) {
        FlowNextRequest request = new FlowNextRequest(source, tenantId, id, taskId, actor, approved);
        return flowBusinessClient.next(request);
    }

    @Override
    public FlowBusinessState revert(Integer tenantId, String id, String actor) {
        FlowRevertRequest request = new FlowRevertRequest(source, tenantId, id, actor);
        return flowBusinessClient.revert(request);
    }

    @Override
    public boolean participant(Integer tenantId, String id, String userAccount) {
        return flowBusinessClient.participant(source, tenantId, id, userAccount);
    }

    @Override
    public FlowBusinessState syncProcess(Integer tenantId, String id, String definition, String applicant,
                                         Map<String, Object> variables, String processId, boolean revertRequested) {
        FlowBusinessState state = processId == null ? start(tenantId, id, definition, applicant, variables) : info(tenantId, id);
        if (revertRequested && ("APPROVING".equals(state.status()) || "SUSPENDED".equals(state.status()))) {
            try {
                return revert(tenantId, id, applicant);
            } catch (HttpHintException exception) {
                if (exception.getStatus() != CONFLICT.getStatus()) {
                    throw exception;
                }
                // 撤回请求发出前流程可能已经结束，重新读取最终状态。
                return info(tenantId, id);
            }
        }
        return state;
    }
}
