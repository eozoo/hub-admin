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
package com.cowave.hub.admin.domain.rbac.biz;

import com.cowave.hub.admin.domain.rbac.entity.SysScope;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface ScopeBiz {

    /**
     * 新增
     */
    void create(SysScope scope, List<Integer> menuIds);

    /**
     * 删除
     */
    void delete(Integer tenantId, List<Integer> scopeIds);

    /**
     * 修改
     */
    void update(SysScope scope, List<Integer> menuIds);

    /**
     * 修改权限内容
     */
    boolean updateContent(SysScope scope);
}
