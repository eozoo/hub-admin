package com.cowave.hub.admin.service.sys;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysDictType;
import com.cowave.hub.admin.domain.sys.entity.command.DictTypeCreate;
import com.cowave.hub.admin.domain.sys.entity.command.DictTypeUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.DictTypeStatusUpdate;
import com.cowave.hub.admin.domain.sys.entity.query.DictTypeQuery;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysDictTypeService {

    /**
     * 列表
     */
    Page<SysDictType> list(DictTypeQuery query, long pageIndex, long pageSize);

    /**
     * 新增
     */
    void create(DictTypeCreate typeCreate);

    /**
     * 修改
     */
    void update(DictTypeUpdate typeUpdate);

    /**
     * 修改状态
     */
    void updateStatus(DictTypeStatusUpdate statusUpdate);

    /**
     * 删除
     */
    void delete(List<Integer> ids);
}
