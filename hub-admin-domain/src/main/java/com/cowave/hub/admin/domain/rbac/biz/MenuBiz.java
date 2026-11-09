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

import com.cowave.hub.admin.domain.rbac.entity.SysMenu;

/**
 * @author shanhuiming
 */
public interface MenuBiz {

    /**
     * 新增
     */
    void add(SysMenu menu);

    /**
     * 删除
     */
    void delete(Integer tenantId, Integer menuId);

    /**
     * 修改
     */
    void update(SysMenu menu);

    /**
     * 修改状态
     */
    void updateStatus(SysMenu menu);
}
