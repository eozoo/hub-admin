package com.cowave.hub.admin.service.sys;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysOperation;
import com.cowave.hub.admin.domain.sys.entity.query.OperationQuery;
import com.cowave.hub.admin.domain.sys.entity.vo.OperationExportVo;
import com.cowave.zoo.framework.access.operation.OperationHandler;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysOperationService extends OperationHandler {

    /**
     * 列表
     */
    Page<SysOperation> list(OperationQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    SysOperation info(String id);

    /**
     * 删除
     */
    void delete(List<String> ids);

    /**
     * 清空
     */
    void clean();

    /**
     * 导出
     */
    List<OperationExportVo> export(OperationQuery query);

    /**
     * 保存日志
     */
    void saveLog(SysOperation operation);
}
