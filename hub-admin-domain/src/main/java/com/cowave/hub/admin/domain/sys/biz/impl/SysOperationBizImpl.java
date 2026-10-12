package com.cowave.hub.admin.domain.sys.biz.impl;

import com.cowave.hub.admin.domain.sys.biz.SysOperationBiz;
import com.cowave.hub.admin.domain.sys.entity.bo.OperationScopeBo;
import com.cowave.hub.admin.domain.sys.entity.SysOperation;
import com.cowave.hub.admin.domain.sys.repository.SysOperationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class SysOperationBizImpl implements SysOperationBiz {
    private final SysOperationRepository operationRepository;

    @Override
    public void delete(OperationScopeBo scope, List<String> ids) {
        operationRepository.delete(scope, ids);
    }

    @Override
    public void clean(OperationScopeBo scope) {
        operationRepository.clean(scope);
    }

    @Override
    public void save(SysOperation operation) {
        operationRepository.save(operation);
    }

}
