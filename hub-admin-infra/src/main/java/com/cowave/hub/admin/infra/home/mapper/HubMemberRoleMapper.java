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
package com.cowave.hub.admin.infra.home.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cowave.hub.admin.domain.home.entity.HubMemberRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import com.cowave.hub.admin.domain.rbac.entity.dto.PermitScopeDto;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface HubMemberRoleMapper extends BaseMapper<HubMemberRole> {

    /**
     * 获取member角色
     */
    @Select("""
            select distinct r.role_code from sys_role r
            join hub_member_role mr on mr.role_id = r.role_id
            where r.tenant_id = #{tenantId} and r.role_status = 1 and mr.member_id = #{memberId}
            order by r.role_code
            """)
    List<String> getRoleCodesByMemberId(Integer tenantId, Integer memberId);

    /**
     * 查询会员权限及数据范围
     */
    @Select("""
            select distinct m.menu_permit as permit, rm.scope_id
            from hub_member_role mr
            join sys_role r on r.role_id = mr.role_id and r.tenant_id = #{tenantId} and r.role_status = 1
            join sys_role_menu rm on rm.tenant_id = r.tenant_id and rm.role_id = r.role_id
            join sys_menu m on m.tenant_id = rm.tenant_id and m.menu_id = rm.menu_id
            where mr.member_id = #{memberId} and m.menu_status = 1 and m.menu_type in ('B', 'C')
              and m.menu_permit is not null
            union
            select m.menu_permit as permit, null as scope_id
            from sys_menu m
            where m.tenant_id = #{tenantId} and m.menu_status = 1 and m.menu_type in ('B', 'C')
              and m.menu_permit is not null and m.is_protected = 0
            """)
    List<PermitScopeDto> queryPermitScopes(Integer tenantId, Integer memberId);
}
