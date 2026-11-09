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
package com.cowave.hub.admin.domain.oa.entity.dto;

/**
 * 待同步到流程服务的请假单据
 *
 * @param tenantId 租户id
 * @param leaveId 请假申请id
 * @param applicant 申请人账号
 * @param deptApprover 部门审批人账号
 * @param hrApprover 人事审批人账号
 * @param processId 已关联的流程实例id
 * @author shanhuiming
 */
public record LeaveSubmissionDto(Integer tenantId, String leaveId, String applicant,
                                 String deptApprover, String hrApprover, String processId) {

}
