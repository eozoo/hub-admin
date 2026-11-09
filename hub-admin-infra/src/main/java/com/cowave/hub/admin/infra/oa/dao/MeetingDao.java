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
package com.cowave.hub.admin.infra.oa.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.oa.entity.query.MeetingQuery;
import com.cowave.hub.admin.domain.oa.entity.OAMeeting;
import com.cowave.hub.admin.domain.oa.repository.MeetingRepository;
import com.cowave.hub.admin.infra.oa.mapper.MeetingMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
public class MeetingDao extends ServiceImpl<MeetingMapper, OAMeeting>
        implements MeetingRepository {
    @Override
    public Page<OAMeeting> queryList(Page<OAMeeting> page, Integer tenantId, String userAccount, MeetingQuery query) {
        return lambdaQuery().eq(OAMeeting::getTenantId, tenantId).eq(OAMeeting::getDeleteRequested, false)
                .and(visible -> visible.eq(OAMeeting::getApplyUser, userAccount)
                        .or().apply("{0} = any(member_users)", userAccount))
                .eq(query.getProcessStatus() != null, OAMeeting::getProcessStatus, query.getProcessStatus())
                .ge(query.getBeginTime() != null, OAMeeting::getEndTime, query.getBeginTime())
                .le(query.getEndTime() != null, OAMeeting::getBeginTime, query.getEndTime())
                .like(StringUtils.isNotBlank(query.getMeetingRoom()), OAMeeting::getMeetingRoomName, query.getMeetingRoom())
                .orderByDesc(OAMeeting::getApplyTime).orderByAsc(OAMeeting::getMeetingId).page(page);
    }

    @Override
    public OAMeeting queryById(Integer tenantId, String id) {
        return lambdaQuery().eq(OAMeeting::getTenantId, tenantId).eq(OAMeeting::getMeetingId, id)
                .eq(OAMeeting::getDeleteRequested, false).one();
    }

    @Override
    public void update(OAMeeting meeting) {
        lambdaUpdate().eq(OAMeeting::getTenantId, meeting.getTenantId())
                .eq(OAMeeting::getMeetingId, meeting.getMeetingId())
                .eq(OAMeeting::getApplyUser, meeting.getApplyUser())
                .eq(OAMeeting::getDeleteRequested, false)
                .set(OAMeeting::getMeetingTopic, meeting.getMeetingTopic())
                .set(OAMeeting::getMeetingRoomName, meeting.getMeetingRoomName())
                .set(OAMeeting::getMeetingMinutes, meeting.getMeetingMinutes())
                .set(OAMeeting::getUpdateBy, meeting.getUpdateBy())
                .set(OAMeeting::getUpdateTime, meeting.getUpdateTime()).update();
    }

    @Override
    public void requestDelete(Integer tenantId, String id, String userAccount) {
        lambdaUpdate().eq(OAMeeting::getTenantId, tenantId).eq(OAMeeting::getMeetingId, id)
                .eq(OAMeeting::getApplyUser, userAccount).eq(OAMeeting::getDeleteRequested, false)
                .set(OAMeeting::getDeleteRequested, true).update();
    }

    @Override
    public List<OAMeeting> claimPendingProcesses() {
        return baseMapper.claimPendingProcesses();
    }

    @Override
    public void updateProcess(Integer tenantId, String id, String processId, Integer processStatus,
                              Integer businessStatus, Date finishTime, Date claimTime) {
        lambdaUpdate().eq(OAMeeting::getTenantId, tenantId).eq(OAMeeting::getMeetingId, id)
                .in(OAMeeting::getProcessStatus, 1, 6)
                .eq(OAMeeting::getNextClaimTime, claimTime)
                .and(condition -> condition.isNull(OAMeeting::getProcessId).or().eq(OAMeeting::getProcessId, processId))
                .set(OAMeeting::getProcessId, processId).set(OAMeeting::getProcessStatus, processStatus)
                .set(OAMeeting::getMeetingStatus, businessStatus).set(OAMeeting::getFinishTime, finishTime).update();
    }
}
