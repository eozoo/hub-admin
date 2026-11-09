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
import com.cowave.hub.admin.domain.rbac.entity.SysMenu;
import com.cowave.hub.admin.domain.rbac.entity.dto.ApiMenuScopeDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.ApiPermitMenu;
import com.cowave.hub.admin.domain.rbac.entity.dto.PermitScopeDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.TokenUserPermitDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface MenuMapper extends BaseMapper<SysMenu> {

    /**
     * 查询管理员菜单
     */
    @Select("""
            select m.*
            from sys_menu m
            where m.tenant_id = #{tenantId}
              and m.menu_status = 1
              and m.menu_type in ('C', 'M')
            order by m.parent_id, m.menu_order
            """)
    List<SysMenu> selectMenusByAdmin(@Param("tenantId") Integer tenantId);

    /**
     * 查询用户授权菜单
     */
    @Select("""
            select distinct m.*
            from sys_menu m
            where m.tenant_id = #{tenantId}
              and m.menu_status = 1
              and m.menu_type in ('C', 'M')
              and (
                    m.is_protected = 0
                    or exists (
                        select 1
                        from sys_user_role ur
                        join sys_role r
                          on r.tenant_id = ur.tenant_id
                         and r.role_id = ur.role_id
                         and r.role_status = 1
                        join sys_role_menu rm
                          on rm.tenant_id = ur.tenant_id
                         and rm.role_id = ur.role_id
                         and rm.menu_id = m.menu_id
                        where ur.tenant_id = #{tenantId}
                          and ur.user_id = #{userId}
                    )
              )
            order by m.parent_id, m.menu_order
            """)
    List<SysMenu> selectMenusByUser(@Param("tenantId") Integer tenantId,
                                    @Param("userId") Integer userId);

    /**
     * 管理员可授权的 API 菜单
     */
    @Select("""
            select m.menu_id, m.parent_id, m.menu_name, m.menu_type, m.menu_permit
            from sys_menu m
            where m.tenant_id = #{tenantId} and m.menu_status = 1 and m.is_protected = 1
            order by m.parent_id, m.menu_order
            """)
    List<ApiPermitMenu> selectApiPermitsByAdmin(@Param("tenantId") Integer tenantId);

    /**
     * 用户已获授权的 API 菜单
     */
    @Select("""
            select distinct m.menu_id, m.parent_id, m.menu_name, m.menu_type, m.menu_permit, m.menu_order
            from sys_menu m
            join sys_role_menu rm on rm.tenant_id = m.tenant_id and rm.menu_id = m.menu_id
            join sys_user_role ur on ur.tenant_id = rm.tenant_id and ur.role_id = rm.role_id
            join sys_role r on r.tenant_id = rm.tenant_id and r.role_id = rm.role_id
            where m.tenant_id = #{tenantId} and ur.user_id = #{userId}
              and m.menu_status = 1 and m.is_protected = 1 and r.role_status = 1
            order by m.parent_id, m.menu_order
            """)
    List<ApiPermitMenu> selectApiPermitsByUser(@Param("tenantId") Integer tenantId,
                                               @Param("userId") Integer userId);

    /**
     * 菜单可选数据范围
     */
    @Select("""
            <script>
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
            select m.menu_id, s.* from sys_scope s
            join covered c on c.tenant_id = s.tenant_id and c.scope_id = s.scope_id
            join sys_menu m on m.tenant_id = c.tenant_id and m.menu_id = c.menu_id
            where m.tenant_id = #{tenantId} and m.menu_id in
              <foreach collection="menuIds" item="menuId" open="(" separator="," close=")">
                  #{menuId}
              </foreach>
            order by m.menu_id, s.scope_id
            </script>
            """)
    List<ApiMenuScopeDto> selectApiScopes(@Param("tenantId") Integer tenantId,
                                          @Param("menuIds") List<Integer> menuIds);

    /**
     * 用户在菜单上已获授权的数据范围
     */
    @Select("""
            <script>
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
            select distinct m.menu_id, s.* from sys_scope s
            join sys_role_menu rm on rm.tenant_id = s.tenant_id and rm.scope_id = s.scope_id
            join sys_menu m on m.tenant_id = rm.tenant_id and m.menu_id = rm.menu_id
            join covered c on c.tenant_id = s.tenant_id and c.scope_id = s.scope_id and c.menu_id = m.menu_id
            join sys_user_role ur on ur.tenant_id = rm.tenant_id and ur.role_id = rm.role_id
            join sys_role r on r.tenant_id = rm.tenant_id and r.role_id = rm.role_id
            where s.tenant_id = #{tenantId} and ur.user_id = #{userId}
              and rm.menu_id in
              <foreach collection="menuIds" item="menuId" open="(" separator="," close=")">
                  #{menuId}
              </foreach>
              and r.role_status = 1
            order by m.menu_id, s.scope_id
            </script>
            """)
    List<ApiMenuScopeDto> selectApiScopesByUser(@Param("tenantId") Integer tenantId,
                                                @Param("userId") Integer userId,
                                                @Param("menuIds") List<Integer> menuIds);

    /**
     * 查询用户权限及数据范围
     */
    @Select("""
            select distinct m.menu_permit as permit,
                            rm.scope_id as scope_id
            from sys_user_role ur
            join sys_role r
              on r.tenant_id = ur.tenant_id
             and r.role_id = ur.role_id
             and r.role_status = 1
            join sys_role_menu rm
              on rm.tenant_id = ur.tenant_id
             and rm.role_id = ur.role_id
            join sys_menu m
              on m.tenant_id = ur.tenant_id
             and m.menu_id = rm.menu_id
            where ur.tenant_id = #{tenantId}
              and ur.user_id = #{userId}
              and m.menu_status = 1
              and m.menu_type in ('B', 'C')
              and m.menu_permit is not null
            order by permit, scope_id
            """)
    List<PermitScopeDto> selectPermitScopes(@Param("tenantId") Integer tenantId,
                                            @Param("userId") Integer userId);

    /**
     * 查询令牌所属用户的当前有效授权
     */
    @Select("""
            <script>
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
            SELECT DISTINCT ur.user_id, r.role_code = 'sysAdmin' AS administrator,
              CASE WHEN r.role_code = 'sysAdmin' THEN '*' ELSE m.menu_permit END AS permit,
              CASE WHEN r.role_code = 'sysAdmin' THEN NULL ELSE rm.scope_id END AS scope_id,
              (rm.scope_id IS NULL OR c.scope_id IS NOT NULL) AS scope_available
            FROM sys_user_role ur
            JOIN sys_role r ON r.tenant_id = ur.tenant_id AND r.role_id = ur.role_id AND r.role_status = 1
            JOIN sys_tenant_user member ON member.tenant_id = ur.tenant_id AND member.user_id = ur.user_id
              AND member.status = 1 AND member.leave_time IS NULL
            JOIN sys_user u ON u.user_id = ur.user_id AND u.user_status = 1 AND u.is_delete = 0
            LEFT JOIN sys_role_menu rm ON rm.tenant_id = ur.tenant_id AND rm.role_id = ur.role_id
            LEFT JOIN sys_menu m ON m.tenant_id = rm.tenant_id AND m.menu_id = rm.menu_id
            LEFT JOIN covered c ON c.tenant_id = rm.tenant_id AND c.scope_id = rm.scope_id AND c.menu_id = m.menu_id
            WHERE ur.tenant_id = #{tenantId} AND ur.user_id IN
              <foreach collection="userIds" item="id" open="(" separator="," close=")">#{id}</foreach>
              AND (r.role_code = 'sysAdmin' OR (m.menu_status = 1 AND m.menu_type IN ('B', 'C')
                AND m.menu_permit IS NOT NULL AND m.menu_permit != ''))
            </script>
            """)
    List<TokenUserPermitDto> queryTokenUserPermits(Integer tenantId, List<Integer> userIds);
}
