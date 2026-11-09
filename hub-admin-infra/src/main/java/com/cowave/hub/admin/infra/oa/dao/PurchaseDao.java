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
import com.cowave.hub.admin.domain.oa.entity.query.PurchaseQuery;
import com.cowave.hub.admin.domain.oa.entity.OAPurchase;
import com.cowave.hub.admin.domain.oa.repository.PurchaseRepository;
import com.cowave.hub.admin.infra.oa.mapper.PurchaseMapper;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
public class PurchaseDao extends ServiceImpl<PurchaseMapper, OAPurchase>
        implements PurchaseRepository {
    @Override
    public Page<OAPurchase> queryList(Page<OAPurchase> page, Integer tenantId, String userAccount, PurchaseQuery query) {
        return lambdaQuery().eq(OAPurchase::getTenantId, tenantId).eq(OAPurchase::getDeleteRequested, false)
                .and(visible -> visible.eq(OAPurchase::getApplyUser, userAccount)
                        .or().eq(OAPurchase::getDeptApprover, userAccount)
                        .or().eq(OAPurchase::getFinanceApprover, userAccount)
                        .or().eq(OAPurchase::getGeneralApprover, userAccount)
                        .or().eq(OAPurchase::getCashierUser, userAccount))
                .like(StringUtils.isNotBlank(query.getApplyUser()), OAPurchase::getApplyUserName, query.getApplyUser())
                .eq(query.getProcessStatus() != null, OAPurchase::getProcessStatus, query.getProcessStatus())
                .ge(query.getBeginTime() != null, OAPurchase::getApplyTime, query.getBeginTime())
                .le(query.getEndTime() != null, OAPurchase::getApplyTime, query.getEndTime())
                .orderByDesc(OAPurchase::getApplyTime).orderByAsc(OAPurchase::getPurchaseId).page(page);
    }

    @Override
    public OAPurchase queryById(Integer tenantId, String id) {
        return lambdaQuery().eq(OAPurchase::getTenantId, tenantId).eq(OAPurchase::getPurchaseId, id)
                .eq(OAPurchase::getDeleteRequested, false).one();
    }

    @Override
    public void update(OAPurchase purchase) {
        lambdaUpdate().eq(OAPurchase::getTenantId, purchase.getTenantId())
                .eq(OAPurchase::getPurchaseId, purchase.getPurchaseId())
                .eq(OAPurchase::getApplyUser, purchase.getApplyUser())
                .eq(OAPurchase::getDeleteRequested, false)
                .set(OAPurchase::getContent, purchase.getContent())
                .set(OAPurchase::getUpdateBy, purchase.getUpdateBy())
                .set(OAPurchase::getUpdateTime, purchase.getUpdateTime()).update();
    }

    @Override
    public void requestDelete(Integer tenantId, String id, String userAccount) {
        lambdaUpdate().eq(OAPurchase::getTenantId, tenantId).eq(OAPurchase::getPurchaseId, id)
                .eq(OAPurchase::getApplyUser, userAccount).eq(OAPurchase::getDeleteRequested, false)
                .set(OAPurchase::getDeleteRequested, true).update();
    }

    @Override
    public List<OAPurchase> claimPendingProcesses() {
        return baseMapper.claimPendingProcesses();
    }

    @Override
    public void updateProcess(Integer tenantId, String id, String processId, Integer processStatus,
                              Integer businessStatus, Date finishTime, Date claimTime) {
        lambdaUpdate().eq(OAPurchase::getTenantId, tenantId).eq(OAPurchase::getPurchaseId, id)
                .in(OAPurchase::getProcessStatus, 1, 6)
                .eq(OAPurchase::getNextClaimTime, claimTime)
                .and(condition -> condition.isNull(OAPurchase::getProcessId).or().eq(OAPurchase::getProcessId, processId))
                .set(OAPurchase::getProcessId, processId).set(OAPurchase::getProcessStatus, processStatus)
                .set(OAPurchase::getPurchaseStatus, businessStatus).set(OAPurchase::getFinishTime, finishTime).update();
    }
}
