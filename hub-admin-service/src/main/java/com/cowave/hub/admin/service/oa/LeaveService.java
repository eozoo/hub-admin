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
package com.cowave.hub.admin.service.oa;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.oa.entity.OALeave;
import com.cowave.hub.admin.domain.oa.entity.command.LeaveSubmit;
import com.cowave.hub.flow.rpc.proto.entity.business.FlowBusinessState;

/**
 * @author shanhuiming
 */
public interface LeaveService {

    /**
     * 列表
     */
    Page<OALeave> list(long pageIndex, long pageSize);

    /**
     * 提交
     */
    String submit(LeaveSubmit submit);

    /**
     * 详情
     */
    OALeave info(String id);

    /**
     * 流程详情
     */
    FlowBusinessState process(String id);

    /**
     * 审批
     */
    void decide(String id, String taskId, boolean approved);

    /**
     * 撤回
     */
    void withdraw(String id);

    /**
     * 同步流程
     */
    void syncProcesses();
}
