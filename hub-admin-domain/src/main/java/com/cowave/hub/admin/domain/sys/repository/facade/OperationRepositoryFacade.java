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
import com.cowave.hub.admin.domain.sys.entity.SysOperation;
import com.cowave.hub.admin.domain.sys.entity.bo.OperationScopeBo;
import com.cowave.hub.admin.domain.sys.entity.query.OperationQuery;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface OperationRepositoryFacade {

    /**
     * 列表
     */
    Page<SysOperation> queryList(OperationScopeBo scope, OperationQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    SysOperation queryById(OperationScopeBo scope, String id);

    /**
     * 导出
     */
    List<SysOperation> queryExportList(OperationScopeBo scope, OperationQuery query);
}
