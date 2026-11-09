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
package com.cowave.hub.admin.infra.oa.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cowave.hub.admin.domain.oa.entity.OALeave;
import com.cowave.hub.admin.domain.oa.entity.dto.LeaveSubmissionDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface LeaveMapper extends BaseMapper<OALeave> {

    /**
     * 列表
     */
    @Select("""
            select * from oa_leave
            where tenant_id = #{tenantId}
              and #{userAccount} in (apply_user, dept_approver, hr_approver)
            order by apply_time desc, leave_id
            """)
    Page<OALeave> queryList(Page<OALeave> page, Integer tenantId, String userAccount);

    /**
     * 详情
     */
    @Select("""
            select * from oa_leave
            where tenant_id = #{tenantId} and leave_id = #{id}
              and #{userAccount} in (apply_user, dept_approver, hr_approver)
            """)
    OALeave queryInfo(Integer tenantId, String userAccount, String id);

    /**
     * 领取待同步单据
     */
    @Select(value = """
            with pending as (
                select leave_id from oa_leave
                where process_status in (1, 6) and next_claim_time <= statement_timestamp()
                order by next_claim_time, leave_id
                limit 20 for update skip locked
            )
            update oa_leave l set next_claim_time = statement_timestamp() + interval '30 seconds'
            from pending p where l.leave_id = p.leave_id
            returning l.tenant_id, l.leave_id, l.apply_user as applicant,
                      l.dept_approver, l.hr_approver,
                      l.process_id
            """, affectData = true)
    List<LeaveSubmissionDto> claimPendingProcesses();
}
