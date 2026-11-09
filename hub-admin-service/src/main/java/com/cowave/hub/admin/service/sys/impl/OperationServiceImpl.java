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
package com.cowave.hub.admin.service.sys.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.rbac.entity.SysScope;
import com.cowave.hub.admin.domain.rbac.repository.facade.ScopeRepositoryFacade;
import com.cowave.hub.admin.domain.sys.biz.OperationBiz;
import com.cowave.hub.admin.domain.sys.entity.SysOperation;
import com.cowave.hub.admin.domain.sys.entity.bo.OperationScopeBo;
import com.cowave.hub.admin.domain.sys.entity.query.OperationQuery;
import com.cowave.hub.admin.domain.sys.entity.vo.OperationExportVo;
import com.cowave.hub.admin.domain.sys.repository.facade.OperationRepositoryFacade;
import com.cowave.hub.admin.service.sys.OperationService;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.framework.access.operation.OperationInfo;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class OperationServiceImpl implements OperationService {
    private final OperationRepositoryFacade operationRepositoryFacade;
    private final OperationBiz operationBiz;
    private final ScopeRepositoryFacade scopeRepositoryFacade;

    @Override
    public Page<SysOperation> list(OperationQuery query, long pageIndex, long pageSize) {
        validTimeRange(query);
        HttpAsserts.isTrue(pageIndex > 0 && pageSize > 0 && pageSize <= 1000
                && pageIndex <= 25000 / pageSize, BAD_REQUEST, "{admin.operation.page.invalid}");
        return operationRepositoryFacade.queryList(resolveScope(), query, pageIndex, pageSize);
    }

    @Override
    public SysOperation info(String id) {
        return operationRepositoryFacade.queryById(resolveScope(), id);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<String> ids) {
        operationBiz.delete(resolveScope(), ids);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void clean() {
        operationBiz.clean(resolveScope());
    }

    @Override
    public List<OperationExportVo> export(OperationQuery query) {
        validTimeRange(query);
        return Collections.copyToList(operationRepositoryFacade.queryExportList(resolveScope(), query), OperationExportVo::fromOperation);
    }

    @Override
    public void handle(OperationInfo opInfo, Map<String, Object> args, Object resp, Exception exception) {
        SysOperation operation = SysOperation.fromOperation(opInfo);
        operation.setAccess(Access.accessInfo());
        operation.setIp(Access.accessIp());
        operation.setUrl(Access.accessMethod() + " " + Access.accessUrl());
        operation.setOpTime(Access.accessTime());
        Map<String, Object> request = new LinkedHashMap<>();
        if (Access.getAccessLogParams() != null) {
            request.putAll(Access.getAccessLogParams());
        }
        // 请求日志不含路径变量，补齐数字标识，便于解释删除和关联操作的目标。
        Map<String, Object> params = new LinkedHashMap<>();
        if (request.get("params") instanceof Map<?, ?> queryParams) {
            queryParams.forEach((key, value) -> params.put(String.valueOf(key), value));
        }
        args.forEach((name, value) -> {
            if (value instanceof Number || value instanceof Collection<?> values
                    && !values.isEmpty() && values.stream().allMatch(Number.class::isInstance)) {
                params.put(name, value);
            }
        });
        if (!params.isEmpty()) {
            request.put("params", params);
        }
        operation.setRequest(request);
        operation.setResponse(resp);
        operationBiz.save(operation);
    }

    @Override
    public void saveLog(SysOperation operation) {
        operationBiz.save(operation);
    }

    private void validTimeRange(OperationQuery query) {
        if (query.getBeginTime() != null && query.getEndTime() != null) {
            HttpAsserts.isFalse(query.getBeginTime().after(query.getEndTime()), BAD_REQUEST, "{admin.operation.time.invalid}");
        }
    }

    private OperationScopeBo resolveScope() {
        OperationScopeBo scope = new OperationScopeBo();
        Integer tenantId = Access.tenantId();
        scope.setTenantId(tenantId);
        List<Integer> scopeIds = Access.scopeIds();
        if (scopeIds == null || scopeIds.isEmpty()) {
            return scope;
        }

        // 多份授权取并集；已指定范围但无法解析时，不能扩大为租户全部数据。
        scope.setDenied(true);
        for (SysScope rule : scopeRepositoryFacade.queryByIds(tenantId, scopeIds)) {
            if (rule.getScopeContent() == null) {
                continue;
            }
            Object range = rule.getScopeContent().get("scope");
            if ("all".equals(range)) {
                scope.setUserAccount(null);
                scope.setDeptId(null);
                scope.setDenied(false);
                return scope;
            }
            if ("personal".equals(range)) {
                scope.setUserAccount(Access.userAccount());
                scope.setDenied(false);
            } else if ("dept".equals(range)) {
                Integer deptId = Access.deptId();
                if (deptId != null) {
                    scope.setDeptId(deptId);
                    scope.setDenied(false);
                }
            }
        }
        return scope;
    }
}
