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
package com.cowave.hub.admin.domain.sys.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.sys.entity.SysDict;
import com.cowave.hub.admin.domain.sys.entity.SysDictType;
import com.cowave.hub.admin.domain.sys.repository.facade.DictRepositoryFacade;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface DictRepository extends DictRepositoryFacade, IService<SysDict> {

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
