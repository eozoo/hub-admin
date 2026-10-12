package com.cowave.hub.admin.domain.sys.repository;

import com.cowave.hub.admin.domain.sys.entity.bo.OperationScopeBo;
import com.cowave.hub.admin.domain.sys.entity.SysOperation;
import com.cowave.hub.admin.domain.sys.repository.facade.SysOperationRepositoryFacade;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysOperationRepository extends SysOperationRepositoryFacade {

    /**
     * 删除
     */
    void delete(OperationScopeBo scope, List<String> ids);

    /**
     * 清空
     */
    void clean(OperationScopeBo scope);

    /**
     * 保存日志
     */
    void save(SysOperation operation);

}
