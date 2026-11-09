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

import com.cowave.hub.admin.domain.oa.biz.MeetingBiz;

import com.cowave.hub.admin.domain.oa.entity.OAMeeting;
import com.cowave.hub.admin.domain.oa.repository.MeetingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class MeetingBizImpl implements MeetingBiz {
    private final MeetingRepository meetingRepository;

    @Override
    public void submit(OAMeeting meeting) {
        meetingRepository.save(meeting);
    }

    @Override
    public void update(OAMeeting meeting) {
        meetingRepository.update(meeting);
    }

    @Override
    public void requestDelete(Integer tenantId, String id, String userAccount) {
        meetingRepository.requestDelete(tenantId, id, userAccount);
    }

    @Override
    public List<OAMeeting> claimPendingProcesses() {
        return meetingRepository.claimPendingProcesses();
    }

    @Override
    public void updateProcess(Integer tenantId, String id, String processId, Integer processStatus,
                              Integer businessStatus, Date finishTime, Date claimTime) {
        meetingRepository.updateProcess(tenantId, id, processId, processStatus, businessStatus, finishTime, claimTime);
    }
}
