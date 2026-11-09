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
package com.cowave.hub.admin.infra.rbac.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cowave.hub.admin.domain.rbac.entity.SysScope;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import com.cowave.hub.admin.domain.rbac.entity.SysScopeMenu;

/**
 * @author shanhuiming
 */
@Mapper
public interface ScopeMapper extends BaseMapper<SysScope> {

    /**
     * 查询含下级操作的适用关系
     */
    @Select("""
            WITH RECURSIVE covered AS (
                SELECT sm.tenant_id, sm.scope_id, m.menu_id
                FROM sys_scope_menu sm
                JOIN sys_scope s ON s.tenant_id = sm.tenant_id AND s.scope_id = sm.scope_id
                JOIN sys_menu m ON m.tenant_id = sm.tenant_id AND m.menu_id = sm.menu_id
                WHERE sm.tenant_id = #{tenantId} AND m.menu_type IN ('M', 'C')
                UNION
                SELECT c.tenant_id, c.scope_id, m.menu_id
                FROM covered c JOIN sys_menu m ON m.tenant_id = c.tenant_id AND m.parent_id = c.menu_id
            )
            SELECT tenant_id, scope_id, menu_id FROM covered
            ORDER BY scope_id, menu_id
            """)
    List<SysScopeMenu> queryMatchedMenus(Integer tenantId);

    /**
     * 是否存在超出适用菜单的已有授权
     */
    @Select("""
            WITH RECURSIVE covered AS (
                SELECT sm.tenant_id, sm.scope_id, m.menu_id
                FROM sys_scope_menu sm
                JOIN sys_scope s ON s.tenant_id = sm.tenant_id AND s.scope_id = sm.scope_id
                JOIN sys_menu m ON m.tenant_id = sm.tenant_id AND m.menu_id = sm.menu_id
                WHERE sm.tenant_id = #{tenantId} AND m.menu_type IN ('M', 'C')
                UNION
                SELECT c.tenant_id, c.scope_id, m.menu_id
                FROM covered c JOIN sys_menu m ON m.tenant_id = c.tenant_id AND m.parent_id = c.menu_id
            )
            SELECT EXISTS (
                SELECT 1 FROM sys_role_menu rm
                JOIN sys_scope s ON s.tenant_id = rm.tenant_id AND s.scope_id = rm.scope_id
                WHERE rm.tenant_id = #{tenantId}
                  AND NOT EXISTS (SELECT 1 FROM covered c WHERE c.scope_id = rm.scope_id AND c.menu_id = rm.menu_id)
                UNION ALL
                SELECT 1 FROM sys_user_token_menu tm
                JOIN sys_scope s ON s.tenant_id = tm.tenant_id AND s.scope_id = tm.scope_id
                WHERE tm.tenant_id = #{tenantId} AND NOT EXISTS (
                    SELECT 1 FROM covered c JOIN sys_menu m ON m.tenant_id = c.tenant_id AND m.menu_id = c.menu_id
                    WHERE c.scope_id = tm.scope_id AND m.menu_permit = tm.permit)
            )
            """)
    boolean referencesConflict(Integer tenantId);
}
