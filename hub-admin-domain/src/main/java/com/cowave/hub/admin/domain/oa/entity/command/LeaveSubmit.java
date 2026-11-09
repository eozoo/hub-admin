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
package com.cowave.hub.admin.domain.oa.entity.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class LeaveSubmit {

    /**
     * 请假类型
     */
    @NotNull(message = "{admin.flow.leave.type.required}")
    private Integer leaveType;

    /**
     * 请假原因
     */
    @NotBlank(message = "{admin.flow.leave.reason.required}")
    private String reason;

    /**
     * 请假开始时间
     */
    @NotNull(message = "{admin.flow.leave.time.required}")
    private Date beginTime;

    /**
     * 请假结束时间
     */
    @NotNull(message = "{admin.flow.leave.time.required}")
    private Date endTime;

    /**
     * 部门审批人账号
     */
    @NotBlank(message = "{admin.flow.leave.approver.required}")
    private String deptApprover;

    /**
     * 人事审批人账号
     */
    @NotBlank(message = "{admin.flow.leave.approver.required}")
    private String hrApprover;
}
