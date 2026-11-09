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
import com.cowave.hub.admin.domain.rbac.entity.SysRole;
import com.cowave.hub.admin.domain.rbac.entity.dto.ScopeRoleDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface RoleMapper extends BaseMapper<SysRole> {

    /**
     * 查询用户角色编码
     */
    @Select("""
            select distinct r.role_code
            from sys_user_role ur
            join sys_role r
              on r.tenant_id = ur.tenant_id
             and r.role_id = ur.role_id
            where ur.tenant_id = #{tenantId}
              and ur.user_id = #{userId}
              and r.role_status = 1
            order by r.role_code
            """)
    List<String> selectRoleCodes(@Param("tenantId") Integer tenantId,
                                 @Param("userId") Integer userId);

    /**
     * 查询当前租户角色名称
     */
    @Select("""
            select distinct r.role_name
            from sys_user_role ur
            join sys_role r on r.tenant_id = ur.tenant_id and r.role_id = ur.role_id
            where ur.tenant_id = #{tenantId} and ur.user_id = #{userId}
              and r.role_status = 1
            order by r.role_name
            """)
    List<String> selectRoleNames(@Param("tenantId") Integer tenantId,
                                 @Param("userId") Integer userId);

    /**
     * 数据范围引用
     */
    @Select("""
            SELECT rm.role_id, r.role_name, rm.menu_id, m.menu_name, m.menu_permit
            FROM sys_role_menu rm
            JOIN sys_role r ON r.tenant_id = rm.tenant_id AND r.role_id = rm.role_id
            JOIN sys_menu m ON m.tenant_id = rm.tenant_id AND m.menu_id = rm.menu_id
            WHERE rm.tenant_id = #{tenantId} AND rm.scope_id = #{scopeId}
            ORDER BY rm.role_id, rm.menu_id
            """)
    List<ScopeRoleDto> queryScopeReferences(Integer tenantId, Integer scopeId);
}
