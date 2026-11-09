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
import com.cowave.hub.admin.domain.oa.biz.LeaveBiz;
import com.cowave.hub.admin.domain.oa.entity.OALeave;
import com.cowave.hub.admin.domain.oa.entity.command.LeaveSubmit;
import com.cowave.hub.admin.domain.oa.entity.dto.LeaveSubmissionDto;
import com.cowave.hub.admin.domain.oa.repository.facade.LeaveRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.repository.facade.RoleRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.repository.facade.UserRepositoryFacade;
import com.cowave.hub.admin.service.oa.LeaveService;
import com.cowave.hub.flow.rpc.proto.entity.business.FlowBusinessState;
import com.cowave.hub.admin.domain.oa.remote.FlowBusinessRemote;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.http.client.asserts.HttpHintException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;
import static com.cowave.zoo.http.client.constants.HttpCode.CONFLICT;
import static com.cowave.zoo.http.client.constants.HttpCode.NOT_FOUND;

/**
 * @author shanhuiming
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LeaveServiceImpl implements LeaveService {
    private static final String DEPARTMENT_APPROVER_ROLE = "leave_dept_approver";
    private static final String HR_APPROVER_ROLE = "leave_hr_approver";

    private final LeaveBiz leaveBiz;
    private final LeaveRepositoryFacade leaveRepositoryFacade;
    private final UserRepositoryFacade userRepositoryFacade;
    private final FlowBusinessRemote flowBusinessRemote;
    private final RoleRepositoryFacade roleRepositoryFacade;

    @Override
    public Page<OALeave> list(long pageIndex, long pageSize) {
        return leaveRepositoryFacade.queryList(Access.tenantId(), Access.userAccount(), pageIndex, pageSize);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public String submit(LeaveSubmit submit) {
        if (!submit.getEndTime().after(submit.getBeginTime())) {
            throw new HttpHintException(BAD_REQUEST, "{admin.flow.leave.time.invalid}");
        }

        Integer tenantId = Access.tenantId();
        String applicant = Access.userAccount();
        validApprover(tenantId, applicant, submit.getDeptApprover(), DEPARTMENT_APPROVER_ROLE);
        validApprover(tenantId, applicant, submit.getHrApprover(), HR_APPROVER_ROLE);

        OALeave leave = new OALeave();
        leave.setLeaveId(UUID.randomUUID().toString());
        leave.setTenantId(tenantId);
        leave.setLeaveType(submit.getLeaveType());
        leave.setReason(submit.getReason());
        leave.setBeginTime(submit.getBeginTime());
        leave.setEndTime(submit.getEndTime());
        leave.setApplyUser(applicant);
        leave.setApplyUserName(Access.userName());
        leave.setApplyDeptId(Access.deptId());
        leave.setApplyDeptName(Access.deptName());
        leave.setApplyTime(Access.accessTime());
        leave.setUpdateBy(Access.userAccount());
        leave.setUpdateTime(leave.getApplyTime());
        leave.setDeptApprover(submit.getDeptApprover());
        leave.setHrApprover(submit.getHrApprover());
        leaveBiz.submit(leave);
        return leave.getLeaveId();
    }

    @Override
    public OALeave info(String id) {
        Integer tenantId = Access.tenantId();
        String userAccount = Access.userAccount();
        OALeave leave = leaveRepositoryFacade.queryInfo(tenantId, userAccount, id);
        if (leave != null) {
            return leave;
        }

        // 模板覆盖和插入的审批人以流程实际参与关系授权。
        leave = leaveRepositoryFacade.queryById(tenantId, id);
        return leave != null && flowBusinessRemote.participant(tenantId, id, userAccount) ? leave : null;
    }

    @Override
    public FlowBusinessState process(String id) {
        OALeave leave = info(id);
        if (leave == null) {
            throw new HttpHintException(NOT_FOUND);
        }
        if (leave.getProcessId() == null) {
            return null;
        }
        return flowBusinessRemote.info(leave.getTenantId(), id);
    }

    @Override
    public void decide(String id, String taskId, boolean approved) {
        OALeave leave = info(id);
        if (leave == null) {
            throw new HttpHintException(NOT_FOUND);
        }
        saveResult(leave.getTenantId(), id,
                flowBusinessRemote.next(leave.getTenantId(), id, taskId, Access.userAccount(), approved));
    }

    @Override
    public void withdraw(String id) {
        OALeave leave = info(id);
        if (leave == null || !Objects.equals(leave.getApplyUser(), Access.<Integer>userAccount())) {
            throw new HttpHintException(NOT_FOUND);
        }
        if (leave.getProcessId() == null) {
            throw new HttpHintException(CONFLICT, "{admin.flow.leave.pending}");
        }
        saveResult(leave.getTenantId(), id, flowBusinessRemote.revert(leave.getTenantId(), id, Access.userAccount()));
    }

    @Override
    public void syncProcesses() {
        // 每条提交独立处理，连接失败后等待下次领取。
        for (LeaveSubmissionDto submission : leaveBiz.claimPendingProcesses()) {
            try {
                FlowBusinessState state;
                if (submission.processId() == null) {
                    Map<String, Object> variables = Map.of(
                            "deptApprover", submission.deptApprover(), "hrApprover", submission.hrApprover());
                    state = flowBusinessRemote.start(submission.tenantId(), submission.leaveId(), "leave", submission.applicant(), variables);
                } else {
                    state = flowBusinessRemote.info(submission.tenantId(), submission.leaveId());
                }
                saveResult(submission.tenantId(), submission.leaveId(), state);
            } catch (Exception exception) {
                log.warn("Leave flow sync failed: tenant={} id={} reason={}",
                        submission.tenantId(), submission.leaveId(), exception.getMessage());
            }
        }
    }

    private void validApprover(Integer tenantId, String applicant, String approver, String role) {
        SysUser member = userRepositoryFacade.queryEnabledMembersByAccounts(tenantId, List.of(approver))
                .stream().findFirst().orElse(null);
        if (approver.equals(applicant) || member == null
                || !roleRepositoryFacade.queryRoleCodes(tenantId, member.getUserId()).contains(role)) {
            throw new HttpHintException(BAD_REQUEST, "{admin.flow.leave.approver.invalid}");
        }
    }

    private void saveResult(Integer tenantId, String id, FlowBusinessState state) {
        Date finishTime = state.finishTime() == null ? null : Date.from(state.finishTime());
        leaveBiz.updateResult(tenantId, id, state.processId(), state.status(), finishTime);
    }
}
