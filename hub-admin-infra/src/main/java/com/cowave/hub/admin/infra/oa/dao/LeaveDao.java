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
import com.cowave.hub.admin.domain.oa.entity.OALeave;
import com.cowave.hub.admin.domain.oa.entity.dto.LeaveSubmissionDto;
import com.cowave.hub.admin.domain.oa.repository.LeaveRepository;
import com.cowave.hub.admin.infra.oa.mapper.LeaveMapper;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
public class LeaveDao extends ServiceImpl<LeaveMapper, OALeave>
        implements LeaveRepository {

    @Override
    public Page<OALeave> queryList(Integer tenantId, String userAccount, long pageIndex, long pageSize) {
        return baseMapper.queryList(new Page<>(pageIndex, pageSize), tenantId, userAccount);
    }

    @Override
    public OALeave queryInfo(Integer tenantId, String userAccount, String id) {
        return baseMapper.queryInfo(tenantId, userAccount, id);
    }

    @Override
    public OALeave queryById(Integer tenantId, String id) {
        return lambdaQuery().eq(OALeave::getTenantId, tenantId).eq(OALeave::getLeaveId, id).one();
    }

    @Override
    public List<LeaveSubmissionDto> claimPendingProcesses() {
        return baseMapper.claimPendingProcesses();
    }

    @Override
    public void updateResult(Integer tenantId, String id, String processId, Integer status, Date finishTime) {
        lambdaUpdate().eq(OALeave::getTenantId, tenantId).eq(OALeave::getLeaveId, id)
                .in(OALeave::getProcessStatus, 1, 6)
                .and(condition -> condition.isNull(OALeave::getProcessId)
                        .or().eq(OALeave::getProcessId, processId))
                .set(OALeave::getProcessId, processId).set(OALeave::getProcessStatus, status)
                .set(OALeave::getFinishTime, finishTime)
                .set(OALeave::getUpdateTime, new Date()).set(OALeave::getUpdateBy, "system").update();
    }
}
