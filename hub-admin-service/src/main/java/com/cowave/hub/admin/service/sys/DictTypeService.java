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
public interface DictTypeService {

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
