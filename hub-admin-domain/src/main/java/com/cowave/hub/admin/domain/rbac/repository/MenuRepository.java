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
package com.cowave.hub.admin.domain.rbac.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;
import com.cowave.hub.admin.domain.rbac.entity.SysMenu;
import com.cowave.hub.admin.domain.rbac.repository.facade.MenuRepositoryFacade;

/**
 * @author shanhuiming
 */
public interface MenuRepository extends MenuRepositoryFacade, IService<SysMenu> {

    /**
     * 删除菜单
     */
    void deleteMenus(Integer tenantId, List<Integer> menuIds);

    /**
     * 修改
     */
    void updateMenu(SysMenu menu);

    /**
     * 修改状态
     */
    void updateStatus(SysMenu menu);
}
