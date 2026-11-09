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
package com.cowave.hub.admin.domain.oa.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.oa.entity.OAPurchase;
import com.cowave.hub.admin.domain.oa.repository.facade.PurchaseRepositoryFacade;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface PurchaseRepository extends PurchaseRepositoryFacade, IService<OAPurchase> {

    /**
     * 更新业务内容
     */
    void update(OAPurchase purchase);

    /**
     * 登记删除
     */
    void requestDelete(Integer tenantId, String id, String userAccount);

    /**
     * 领取待同步单据
     */
    List<OAPurchase> claimPendingProcesses();

    /**
     * 回填流程状态
     */
    void updateProcess(Integer tenantId, String id, String processId, Integer processStatus,
                       Integer businessStatus, Date finishTime, Date claimTime);
}
