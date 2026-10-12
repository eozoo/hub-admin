package com.cowave.hub.admin.domain.sys.biz;

import com.cowave.hub.admin.domain.sys.entity.SysConfig;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysConfigBiz {

    /**
     * 新增
     */
    void create(SysConfig config);

    /**
     * 删除
     */
    void delete(Integer tenantId, List<Integer> ids);

    /**
     * 修改
     */
    void update(SysConfig config);

    /**
     * 修改状态
     */
    void updateStatus(SysConfig config);

    /**
     * 重置
     */
    void reset(Integer tenantId, String operator, Date operationTime);
}
