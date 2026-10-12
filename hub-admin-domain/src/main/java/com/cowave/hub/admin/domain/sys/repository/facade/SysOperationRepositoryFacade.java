package com.cowave.hub.admin.domain.sys.repository.facade;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysOperation;
import com.cowave.hub.admin.domain.sys.entity.bo.OperationScopeBo;
import com.cowave.hub.admin.domain.sys.entity.query.OperationQuery;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysOperationRepositoryFacade {

    /**
     * 列表
     */
    Page<SysOperation> queryList(OperationScopeBo scope, OperationQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    SysOperation queryById(OperationScopeBo scope, String id);

    /**
     * 导出
     */
    List<SysOperation> queryExportList(OperationScopeBo scope, OperationQuery query);
}
