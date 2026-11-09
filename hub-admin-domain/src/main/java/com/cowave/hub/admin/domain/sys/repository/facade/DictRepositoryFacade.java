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
package com.cowave.hub.admin.domain.sys.repository.facade;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysDictType;
import com.cowave.hub.admin.domain.sys.entity.query.DictTypeQuery;
import com.cowave.hub.admin.domain.sys.entity.SysDict;
import com.cowave.hub.admin.domain.sys.entity.dto.DictDto;
import com.cowave.hub.admin.domain.sys.entity.dto.DictCodeDto;
import com.cowave.hub.admin.domain.sys.entity.query.DictQuery;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface DictRepositoryFacade {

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
    Page<DictDto> queryDictList(Integer tenantId, DictQuery query, long pageIndex, long pageSize);

    /**
     * 字典列表（启用）
     */
    List<SysDict> queryDictListByType(Integer tenantId, String typeCode);

    /**
     * 字典查询
     */
    DictDto queryDictById(Integer tenantId, Long id);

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
    List<DictDto> queryDictExport(Integer tenantId, DictQuery query);

    /**
     * 字典编码列表
     */
    List<DictCodeDto> queryCodeListByType(Integer tenantId, List<String> typeCodes);
    /**
     * 字典编码冲突
     */
    boolean codeConflict(Integer tenantId, String typeCode, String dictCode, Long excludeId);

    /**
     * 默认项冲突
     */
    boolean defaultConflict(Integer tenantId, String typeCode, Long excludeId);
}
