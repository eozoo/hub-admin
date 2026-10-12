package com.cowave.hub.admin.domain.sys.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.sys.entity.SysDict;
import com.cowave.hub.admin.domain.sys.entity.SysDictType;
import com.cowave.hub.admin.domain.sys.repository.facade.SysDictRepositoryFacade;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysDictRepository extends SysDictRepositoryFacade, IService<SysDict> {

    /**
     * 新增类型
     */
    void createType(SysDictType type);

    /**
     * 修改类型
     */
    void updateType(SysDictType type);

    /**
     * 更新字典的类型
     */
    void updateDictTypeCode(SysDictType type, String preTypeCode);

    /**
     * 修改类型状态
     */
    void updateTypeStatus(SysDictType type);

    /**
     * 删除类型
     */
    void deleteTypes(Integer tenantId, List<Integer> ids);

    /**
     * 删除类型对应的字典
     */
    void deleteDictsByTypes(Integer tenantId, List<String> typeCodes);

    /**
     * 修改字典
     */
    void updateDict(SysDict dict);

    /**
     * 删除字典
     */
    void deleteDicts(Integer tenantId, List<Long> ids);

    /**
     * 修改字典状态
     */
    void updateStatus(SysDict dict);
}
