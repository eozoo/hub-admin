package com.cowave.hub.admin.domain.sys.repository.facade;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysDictType;
import com.cowave.hub.admin.domain.sys.entity.query.DictTypeQuery;
import com.cowave.hub.admin.domain.sys.entity.SysDict;
import com.cowave.hub.admin.domain.sys.entity.pto.DictPto;
import com.cowave.hub.admin.domain.sys.entity.pto.DictCodePto;
import com.cowave.hub.admin.domain.sys.entity.query.DictQuery;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysDictRepositoryFacade {

    /**
     * 类型列表
     */
    Page<SysDictType> queryTypeList(Integer tenantId, DictTypeQuery query, long pageIndex, long pageSize);

    /**
     * 类型查询
     */
    SysDictType queryTypeById(Integer tenantId, Integer id);

    /**
     * 类型查询
     */
    SysDictType queryTypeByCode(Integer tenantId, String typeCode);

    /**
     * 类型批量查询
     */
    List<SysDictType> queryTypeByIdList(Integer tenantId, List<Integer> ids);

    /**
     * 类型编码冲突
     */
    boolean typeCodeConflict(Integer tenantId, String typeCode, Integer excludeId);

    /**
     * 字典列表
     */
    Page<DictPto> queryDictList(Integer tenantId, DictQuery query, long pageIndex, long pageSize);

    /**
     * 字典列表（启用）
     */
    List<SysDict> queryDictListByType(Integer tenantId, String typeCode);

    /**
     * 字典查询
     */
    DictPto queryDictById(Integer tenantId, Long id);

    /**
     * 字典查询（启用）
     */
    SysDict queryDictByCode(Integer tenantId, String typeCode, String dictCode);

    /**
     * 字典批量查询
     */
    List<SysDict> queryDictByIdList(Integer tenantId, List<Long> ids);

    /**
     * 字典导出列表
     */
    List<DictPto> queryDictExport(Integer tenantId, DictQuery query);

    /**
     * 字典编码列表
     */
    List<DictCodePto> queryCodeListByType(Integer tenantId, List<String> typeCodes);
    /**
     * 字典编码冲突
     */
    boolean codeConflict(Integer tenantId, String typeCode, String dictCode, Long excludeId);

    /**
     * 默认项冲突
     */
    boolean defaultConflict(Integer tenantId, String typeCode, Long excludeId);
}
