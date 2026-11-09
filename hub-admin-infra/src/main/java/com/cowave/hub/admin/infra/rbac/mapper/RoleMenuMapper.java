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
import com.cowave.hub.admin.domain.rbac.entity.SysRoleMenu;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface RoleMenuMapper extends BaseMapper<SysRoleMenu> {

    /**
     * 保存菜单授权
     */
    @Insert("""
            <script>
            INSERT INTO sys_role_menu (tenant_id, role_id, menu_id, scope_id) VALUES
            <foreach collection="menus" item="menu" separator=",">
              (#{menu.tenantId}, #{menu.roleId}, #{menu.menuId}, #{menu.scopeId})
            </foreach>
            </script>
            """)
    void saveMenus(@Param("menus") List<SysRoleMenu> menus);

    /**
     * 删除角色菜单关联
     */
    @Delete("""
            <script>
            DELETE FROM sys_role_menu WHERE tenant_id = #{tenantId} AND menu_id IN
            <foreach collection="menuIds" item="id" open="(" separator="," close=")">#{id}</foreach>
            </script>
            """)
    void deleteMenusByMenuIds(@Param("tenantId") Integer tenantId, @Param("menuIds") List<Integer> menuIds);
}
