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
package com.cowave.hub.admin.domain.sys.biz;

import com.cowave.hub.admin.domain.sys.entity.SysDictType;
import com.cowave.hub.admin.domain.sys.entity.SysDict;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface DictBiz {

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
