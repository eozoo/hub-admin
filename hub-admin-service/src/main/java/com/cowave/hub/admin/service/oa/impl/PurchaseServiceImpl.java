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
import com.cowave.hub.admin.domain.oa.entity.command.PurchaseCreate;
import com.cowave.hub.admin.domain.oa.entity.command.PurchaseUpdate;
import com.cowave.hub.admin.domain.oa.entity.query.PurchaseQuery;
import com.cowave.hub.admin.domain.oa.biz.PurchaseBiz;
import com.cowave.hub.admin.domain.oa.entity.OAPurchase;
import com.cowave.hub.admin.domain.oa.repository.facade.PurchaseRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.repository.facade.UserRepositoryFacade;
import com.cowave.hub.admin.service.oa.PurchaseService;
import com.cowave.hub.flow.rpc.proto.entity.business.FlowBusinessState;
import com.cowave.hub.admin.domain.oa.remote.FlowBusinessRemote;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PurchaseServiceImpl implements PurchaseService {
    private final PurchaseBiz purchaseBiz;
    private final PurchaseRepositoryFacade purchaseRepositoryFacade;
    private final FlowBusinessRemote flowBusinessRemote;
    private final UserRepositoryFacade userRepositoryFacade;

    @Override
    public Page<OAPurchase> list(PurchaseQuery query) {
        return purchaseRepositoryFacade.queryList(Access.page(), Access.tenantId(), Access.userAccount(), query);
    }

    @Override
    public OAPurchase info(String id) {
        Integer tenantId = Access.tenantId();
        String userAccount = Access.userAccount();
        OAPurchase purchase = purchaseRepositoryFacade.queryById(tenantId, id);
        if (purchase == null || purchase.getApplyUser().equals(userAccount)) {
            return purchase;
        }
        if (userAccount.equals(purchase.getDeptApprover()) || userAccount.equals(purchase.getFinanceApprover())
                || userAccount.equals(purchase.getGeneralApprover()) || userAccount.equals(purchase.getCashierUser())) {
            return purchase;
        }
        if (flowBusinessRemote.participant(tenantId, id, userAccount)) {
            return purchase;
        }
        return null;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(PurchaseCreate create) {
        Integer tenantId = Access.tenantId();
        OAPurchase purchase = new OAPurchase();
        HttpAsserts.notNull(create.getMoney(), BAD_REQUEST, "{admin.flow.purchase.amount.invalid}");
        HttpAsserts.isTrue(create.getMoney().signum() > 0, BAD_REQUEST, "{admin.flow.purchase.amount.invalid}");
        String title = StringUtils.defaultIfBlank(create.getTitle(), create.getContent());
        HttpAsserts.notBlank(title, BAD_REQUEST, "{admin.flow.purchase.title.required}");
        purchase.setPurchaseTitle(StringUtils.abbreviate(title.strip(), 256));
        purchase.setContent(create.getContent());
        purchase.setTotalAmount(create.getMoney());
        List<String> accounts = Stream.of(create.getManager(), create.getFinance(), create.getCashier(), create.getGeneral()).distinct().toList();
        List<SysUser> members = userRepositoryFacade.queryEnabledMembersByAccounts(tenantId, accounts);
        HttpAsserts.equals(accounts.size(), members.size(), BAD_REQUEST, "{admin.flow.member.invalid}");
        purchase.setDeptApprover(create.getManager());
        purchase.setFinanceApprover(create.getFinance());
        purchase.setCashierUser(create.getCashier());
        purchase.setGeneralApprover(create.getGeneral());
        purchase.setPurchaseId(UUID.randomUUID().toString());
        purchase.setTenantId(tenantId);
        purchase.setApplyUser(Access.userAccount());
        purchase.setApplyUserName(Access.userName());
        purchase.setApplyDeptId(Access.deptId());
        purchase.setApplyDeptName(Access.deptName());
        Date time = Access.accessTime();
        purchase.setApplyTime(time);
        purchase.setUpdateTime(time);
        purchase.setUpdateBy(Access.userAccount());
        purchaseBiz.submit(purchase);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(PurchaseUpdate update) {
        OAPurchase purchase = new OAPurchase();
        purchase.setContent(update.getContent());
        purchase.setPurchaseId(update.getId());
        purchase.setTenantId(Access.tenantId());
        purchase.setApplyUser(Access.userAccount());
        purchase.setUpdateBy(Access.userAccount());
        purchase.setUpdateTime(Access.accessTime());
        purchaseBiz.update(purchase);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(String[] ids) {
        Integer tenantId = Access.tenantId();
        String userAccount = Access.userAccount();
        for (String id : ids) {
            purchaseBiz.requestDelete(tenantId, id, userAccount);
        }
    }

    @Override
    public void syncProcesses() {
        for (OAPurchase purchase : purchaseBiz.claimPendingProcesses()) {
            try {
                Map<String, Object> variables = Map.of("manager", purchase.getDeptApprover(), "finance", purchase.getFinanceApprover(),
                        "cashier", purchase.getCashierUser(), "general", purchase.getGeneralApprover(),
                        "requireGeneral", purchase.getTotalAmount().compareTo(BigDecimal.valueOf(10_000)) > 0);
                FlowBusinessState state = flowBusinessRemote.syncProcess(purchase.getTenantId(), purchase.getPurchaseId(),
                        "purchase", purchase.getApplyUser(), variables, purchase.getProcessId(),
                        purchase.getDeleteRequested());
                int businessStatus = switch (state.status()) {
                    case "APPROVED" -> 4;
                    case "REJECTED", "WITHDRAWN", "TERMINATED" -> 5;
                    default -> switch (StringUtils.defaultString(state.formKey())) {
                        case "purchase-cashier" -> 2;
                        case "purchase-consignee" -> 3;
                        default -> 0;
                    };
                };
                purchaseBiz.updateProcess(purchase.getTenantId(), purchase.getPurchaseId(), state.processId(),
                        FlowBusinessRemote.toProcessStatus(state.status()), businessStatus, state.finishTime() == null ? null : Date.from(state.finishTime()),
                        purchase.getNextClaimTime());
            } catch (Exception exception) {
                log.warn("Purchase flow sync failed: id={} reason={}", purchase.getPurchaseId(), exception.getMessage());
            }
        }
    }
}
