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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.rbac.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac.entity.vo.TenantManagerVo;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Date;

/**
 * @author shanhuiming
 */
@Mapper
public interface TenantMapper extends BaseMapper<SysTenant> {

    /**
     * 查询管理员
     */
    @Select("""
            select u.user_id, u.user_account, u.user_name, u.user_avatar, u.user_phone, u.user_email
            from sys_user_role ur
            join sys_role r on r.role_id = ur.role_id and r.tenant_id = ur.tenant_id
            join sys_user u on u.user_id = ur.user_id and u.is_delete = 0
            join sys_tenant_user tu on tu.tenant_id = ur.tenant_id and tu.user_id = ur.user_id
            where ur.tenant_id = #{tenantId} and r.role_code = 'sysAdmin'
              and tu.leave_time is null
            order by u.user_id
            """)
    Page<TenantManagerVo> queryListManager(Page<TenantManagerVo> page, @Param("tenantId") Integer tenantId);

    /**
     * 编码不可复用
     */
    @Select("select count(*) from sys_tenant where tenant_code = #{tenantCode}")
    long existsByCode(@Param("tenantCode") String tenantCode);

    /**
     * 批量复制模板角色、菜单及授权；新 ID 不依赖固定偏移量
     */
    @Insert("""
            with system_tenant as (
                select tenant_id from sys_tenant where tenant_code = 'hub' and is_delete = 0
            ), role_map as materialized (
                select r.*, nextval(pg_get_serial_sequence('sys_role', 'role_id')) as new_id
                from sys_role r join system_tenant s on s.tenant_id = r.tenant_id
                where r.is_template = 1
            ), menu_map as materialized (
                select m.*, nextval(pg_get_serial_sequence('sys_menu', 'menu_id')) as new_id
                from sys_menu m join system_tenant s on s.tenant_id = m.tenant_id
                where m.is_template = 1
            ), roles as (
                insert into sys_role (role_id, tenant_id, role_code, role_name, role_type,
                    role_status, is_template, remark, create_by, create_time, update_by, update_time)
                select new_id, #{tenantId}, role_code,
                    case when role_code = 'sysAdmin' then #{managerRoleName} else role_name end, role_type,
                    role_status, 0, remark, #{operator}, #{operationTime}, #{operator}, #{operationTime} from role_map
                returning role_id
            ), menus as (
                insert into sys_menu (menu_id, parent_id, tenant_id, menu_name,
                    menu_order, menu_permit, menu_path, menu_param, menu_type, menu_icon, component,
                    menu_status, is_frame, is_cache, is_visible, is_protected, is_template,
                    remark, create_by, create_time, update_by, update_time)
                select m.new_id, coalesce(p.new_id, 0), #{tenantId}, m.menu_name,
                    m.menu_order, m.menu_permit, m.menu_path, m.menu_param, m.menu_type, m.menu_icon,
                    m.component, m.menu_status, m.is_frame, m.is_cache, m.is_visible,
                    m.is_protected, 0, m.remark, #{operator}, #{operationTime}, #{operator}, #{operationTime}
                from menu_map m left join menu_map p on p.menu_id = m.parent_id
                returning menu_id
            )
            insert into sys_role_menu (tenant_id, role_id, menu_id, scope_id)
            select #{tenantId}, r.new_id, m.new_id, null
            from sys_role_menu rm join role_map r on r.role_id = rm.role_id
            join menu_map m on m.menu_id = rm.menu_id
            """)
    void initializeTenant(@Param("tenantId") Integer tenantId, @Param("operator") String operator,
                          @Param("operationTime") Date operationTime, @Param("managerRoleName") String managerRoleName);

    /**
     * 原子增加人数，公共租户或上限为0时不限制人数
     */
    @Update("""
            update sys_tenant set user_count = user_count + 1
            where tenant_id = #{tenantId} and is_delete = 0
              and (tenant_type = 'public' or user_limit is null or user_limit = 0 or user_count < user_limit)
            """)
    int incrementUserCount(@Param("tenantId") Integer tenantId);

}
