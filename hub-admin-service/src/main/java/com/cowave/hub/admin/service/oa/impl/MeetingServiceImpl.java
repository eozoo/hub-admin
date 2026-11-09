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
package com.cowave.hub.admin.service.oa.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.oa.entity.command.MeetingCreate;
import com.cowave.hub.admin.domain.oa.entity.command.MeetingUpdate;
import com.cowave.hub.admin.domain.oa.entity.query.MeetingQuery;
import com.cowave.hub.admin.domain.oa.biz.MeetingBiz;
import com.cowave.hub.admin.domain.oa.entity.OAMeeting;
import com.cowave.hub.admin.domain.oa.repository.facade.MeetingRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.repository.facade.UserRepositoryFacade;
import com.cowave.hub.admin.service.oa.MeetingService;
import com.cowave.hub.flow.rpc.proto.entity.business.FlowBusinessState;
import com.cowave.hub.admin.domain.oa.remote.FlowBusinessRemote;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MeetingServiceImpl implements MeetingService {
    private final MeetingBiz meetingBiz;
    private final MeetingRepositoryFacade meetingRepositoryFacade;
    private final FlowBusinessRemote flowBusinessRemote;
    private final UserRepositoryFacade userRepositoryFacade;

    @Override
    public Page<OAMeeting> list(MeetingQuery query) {
        return meetingRepositoryFacade.queryList(Access.page(), Access.tenantId(), Access.userAccount(), query);
    }

    @Override
    public OAMeeting info(String id) {
        Integer tenantId = Access.tenantId();
        String userAccount = Access.userAccount();
        OAMeeting meeting = meetingRepositoryFacade.queryById(tenantId, id);
        if (meeting == null || meeting.getApplyUser().equals(userAccount)) {
            return meeting;
        }
        if (meeting.getMemberUsers().contains(userAccount)) {
            return meeting;
        }
        if (flowBusinessRemote.participant(tenantId, id, userAccount)) {
            return meeting;
        }
        return null;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(MeetingCreate create) {
        Integer tenantId = Access.tenantId();
        OAMeeting meeting = new OAMeeting();
        HttpAsserts.notBlank(create.getMeetingTopic(), BAD_REQUEST, "{admin.flow.meeting.topic.required}");
        HttpAsserts.notNull(create.getBeginTime(), BAD_REQUEST, "{admin.flow.meeting.time.invalid}");
        HttpAsserts.notNull(create.getEndTime(), BAD_REQUEST, "{admin.flow.meeting.time.invalid}");
        HttpAsserts.isTrue(create.getBeginTime().before(create.getEndTime()), BAD_REQUEST, "{admin.flow.meeting.time.invalid}");
        HttpAsserts.notEmpty(create.getMembers(), BAD_REQUEST, "{admin.flow.member.invalid}");
        List<String> accounts = create.getMembers().stream().distinct().toList();
        List<SysUser> members = userRepositoryFacade.queryEnabledMembersByAccounts(tenantId, accounts);
        HttpAsserts.equals(accounts.size(), members.size(), BAD_REQUEST, "{admin.flow.member.invalid}");
        meeting.setMemberUsers(accounts);
        meeting.setBeginTime(create.getBeginTime());
        meeting.setEndTime(create.getEndTime());
        meeting.setMeetingTopic(create.getMeetingTopic());
        meeting.setMeetingRoomName(create.getMeetingRoom());
        meeting.setMeetingAgenda(create.getContent());
        meeting.setMeetingId(UUID.randomUUID().toString());
        meeting.setTenantId(tenantId);
        meeting.setApplyUser(Access.userAccount());
        meeting.setApplyUserName(Access.userName());
        meeting.setApplyDeptId(Access.deptId());
        meeting.setApplyDeptName(Access.deptName());
        Date time = Access.accessTime();
        meeting.setApplyTime(time);
        meeting.setUpdateTime(time);
        meeting.setUpdateBy(Access.userAccount());
        meetingBiz.submit(meeting);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(MeetingUpdate update) {
        OAMeeting meeting = new OAMeeting();
        HttpAsserts.notBlank(update.getMeetingTopic(), BAD_REQUEST, "{admin.flow.meeting.topic.required}");
        meeting.setMeetingTopic(update.getMeetingTopic());
        meeting.setMeetingRoomName(update.getMeetingRoom());
        meeting.setMeetingMinutes(update.getContent());
        meeting.setMeetingId(update.getId());
        meeting.setTenantId(Access.tenantId());
        meeting.setApplyUser(Access.userAccount());
        meeting.setUpdateBy(Access.userAccount());
        meeting.setUpdateTime(Access.accessTime());
        meetingBiz.update(meeting);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(String[] ids) {
        Integer tenantId = Access.tenantId();
        String userAccount = Access.userAccount();
        for (String id : ids) {
            meetingBiz.requestDelete(tenantId, id, userAccount);
        }
    }

    @Override
    public void syncProcesses() {
        for (OAMeeting meeting : meetingBiz.claimPendingProcesses()) {
            try {
                Map<String, Object> variables = Map.of("applyUser", meeting.getApplyUser(), "members", meeting.getMemberUsers());
                FlowBusinessState state = flowBusinessRemote.syncProcess(meeting.getTenantId(), meeting.getMeetingId(),
                        "meeting", meeting.getApplyUser(), variables, meeting.getProcessId(),
                        meeting.getDeleteRequested());
                int businessStatus = switch (state.status()) {
                    case "APPROVED" -> 3;
                    case "REJECTED", "WITHDRAWN", "TERMINATED" -> 4;
                    default -> "meeting-summary".equals(state.formKey()) ? 2 : 1;
                };
                meetingBiz.updateProcess(meeting.getTenantId(), meeting.getMeetingId(), state.processId(),
                        FlowBusinessRemote.toProcessStatus(state.status()), businessStatus, state.finishTime() == null ? null : Date.from(state.finishTime()),
                        meeting.getNextClaimTime());
            } catch (Exception exception) {
                log.warn("Meeting flow sync failed: id={} reason={}", meeting.getMeetingId(), exception.getMessage());
            }
        }
    }
}
