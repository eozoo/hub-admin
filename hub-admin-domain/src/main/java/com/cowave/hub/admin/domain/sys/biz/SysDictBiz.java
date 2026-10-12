package com.cowave.hub.admin.domain.sys.biz;

import com.cowave.hub.admin.domain.sys.entity.SysDictType;
import com.cowave.hub.admin.domain.sys.entity.SysDict;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysDictBiz {

    /**
     * 新增类型
     */
    void createType(SysDictType type);

    /**
     * 修改类型
     */
    void updateType(SysDictType type);

    /**
     * 修改类型状态
     */
    void updateTypeStatus(SysDictType type);

    /**
     * 删除类型
     */
    void deleteTypes(Integer tenantId, List<Integer> ids);

    /**
     * 新增字典
     */
    void create(SysDict dict);

    /**
     * 修改字典
     */
    void update(SysDict dict);

    /**
     * 删除字典
     */
    void delete(Integer tenantId, List<Long> ids);

    /**
     * 修改字典状态
     */
    void updateStatus(SysDict dict);
}
