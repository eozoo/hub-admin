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
/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.cowave.hub.admin.infra.rbac.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cowave.hub.admin.domain.rbac.entity.SysTenantUser;
import com.cowave.hub.admin.domain.rbac.entity.dto.TenantAccessDto;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;

/**
 * @author shanhuiming
 */
@Mapper
public interface TenantUserMapper extends BaseMapper<SysTenantUser> {

    /**
     * 恢复离开的成员关系，不覆盖在职成员资料和状态
     */
    @Insert("""
            insert into sys_tenant_user
                (tenant_id, user_id, user_code, status, is_default,
                 join_time, create_by, create_time, update_by, update_time)
            values (#{tenantId}, #{userId}, #{userCode}, 1,
                    case when exists (select 1 from sys_tenant_user
                        where user_id = #{userId} and is_default = 1 and status = 1)
                        then 0 else 1 end, #{operationTime}, #{operator}, #{operationTime}, #{operator}, #{operationTime})
            on conflict (tenant_id, user_id) do update
                set leave_time = null, status = 1, join_time = #{operationTime},
                    is_default = case when exists (select 1 from sys_tenant_user other
                        where other.user_id = #{userId} and other.tenant_id <> #{tenantId}
                        and other.is_default = 1 and other.status = 1) then 0 else sys_tenant_user.is_default end,
                    update_by = #{operator}, update_time = #{operationTime}
                where sys_tenant_user.leave_time is not null
            """)
    int joinMember(@Param("tenantId") Integer tenantId, @Param("userId") Integer userId,
                    @Param("userCode") String userCode, @Param("operator") String operator,
                    @Param("operationTime") Date operationTime);

    /**
     * 查询用户登录时使用的租户及主部门
     */
    @Select("""
            with active_tenant as (
                select t.tenant_id,
                       t.tenant_code,
                       t.tenant_type,
                       u.user_type,
                       tu.user_code,
                       u.user_name,
                       d.dept_id,
                       d.dept_code,
                       d.dept_name,
                       tu.is_default,
                       count(*) filter (where t.tenant_type <> 'public') over () as formal_count
                from sys_tenant_user tu
                join sys_tenant t on t.tenant_id = tu.tenant_id
                join sys_user u on u.user_id = tu.user_id
                left join lateral (
                    select distinct own.dept_id from sys_user_dept own
                    join sys_dept primary_dept on primary_dept.tenant_id = own.tenant_id
                      and primary_dept.dept_id = own.dept_id
                    where own.tenant_id = tu.tenant_id and own.user_id = tu.user_id and own.is_primary = 1
                    order by own.dept_id limit 1
                ) ud on true
                left join sys_dept d
                  on d.tenant_id = tu.tenant_id
                 and d.dept_id = ud.dept_id
                where tu.user_id = #{userId}
                  and tu.status = 1
                  and tu.leave_time is null
                  and u.is_delete = 0
                  and t.status = 1
                  and t.is_delete = 0
                  and (t.expire_time is null or t.expire_time > current_timestamp)
            )
            select tenant_id,
                   tenant_code,
                   user_type,
                   user_code,
                   user_name,
                   dept_id,
                   dept_code,
                   dept_name
            from active_tenant
            order by is_default desc,
                     case
                         when tenant_type <> 'public' and formal_count = 1 then 1
                         when tenant_type = 'public' then 2
                         else 3
                     end,
                     tenant_id
            limit 1
            """)
    TenantAccessDto selectLoginTenant(@Param("userId") Integer userId);

    /**
     * 查询用户在当前租户的有效成员关系和主部门
     */
    @Select("""
            select t.tenant_id,
                   t.tenant_code,
                   u.user_type,
                   tu.user_code,
                   u.user_name,
                   d.dept_id,
                   d.dept_code,
                   d.dept_name
            from sys_tenant_user tu
            join sys_tenant t on t.tenant_id = tu.tenant_id
            join sys_user u on u.user_id = tu.user_id
            left join lateral (
                    select distinct own.dept_id from sys_user_dept own
                    join sys_dept primary_dept on primary_dept.tenant_id = own.tenant_id
                      and primary_dept.dept_id = own.dept_id
                    where own.tenant_id = tu.tenant_id and own.user_id = tu.user_id and own.is_primary = 1
                    order by own.dept_id limit 1
                ) ud on true
            left join sys_dept d
              on d.tenant_id = tu.tenant_id
             and d.dept_id = ud.dept_id
            where tu.user_id = #{userId}
              and tu.tenant_id = #{tenantId}
              and tu.status = 1
              and tu.leave_time is null
              and u.is_delete = 0
              and t.status = 1
              and t.is_delete = 0
              and (t.expire_time is null or t.expire_time > current_timestamp)
            """)
    TenantAccessDto selectTenantAccess(@Param("userId") Integer userId, @Param("tenantId") Integer tenantId);

}
