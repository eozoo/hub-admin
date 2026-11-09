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
package com.cowave.hub.admin.domain.oa.biz.impl;

import com.cowave.hub.admin.domain.oa.biz.LeaveBiz;
import com.cowave.hub.admin.domain.oa.entity.OALeave;
import com.cowave.hub.admin.domain.oa.entity.dto.LeaveSubmissionDto;
import com.cowave.hub.admin.domain.oa.remote.FlowBusinessRemote;
import com.cowave.hub.admin.domain.oa.repository.LeaveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class LeaveBizImpl implements LeaveBiz {
    private final LeaveRepository leaveRepository;

    @Override
    public void submit(OALeave leave) {
        leaveRepository.save(leave);
    }

    @Override
    public List<LeaveSubmissionDto> claimPendingProcesses() {
        return leaveRepository.claimPendingProcesses();
    }

    @Override
    public void updateResult(Integer tenantId, String id, String processId, String status, Date finishTime) {
        int leaveStatus = FlowBusinessRemote.toProcessStatus(status);
        leaveRepository.updateResult(tenantId, id, processId, leaveStatus, finishTime);
    }
}
