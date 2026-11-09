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

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptUserDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.RoleUserDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserNameDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserDto;
import com.cowave.hub.admin.domain.rbac.entity.query.DeptUserQuery;
import com.cowave.hub.admin.domain.rbac.entity.query.RoleUserQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface UserMapper extends BaseMapper<SysUser> {

    /**
     * 成员列表
     */
    @Select("""
            SELECT u.user_id, u.user_account, u.user_name, u.user_avatar, u.user_nick,
              u.user_sex, u.user_phone, u.user_email, m.create_time, m.update_time,
              m.user_code, m.status AS member_status, m.user_rank, m.remark AS member_remark,
              org.dept_name, org.post_name, roles.role_names
            FROM sys_user u
            JOIN sys_tenant_user m ON m.user_id = u.user_id AND m.tenant_id = #{tenantId} AND m.leave_time IS NULL
            LEFT JOIN LATERAL (
              SELECT STRING_AGG(DISTINCT d.dept_name, ' / ' ORDER BY d.dept_name) AS dept_name,
                STRING_AGG(DISTINCT p.post_name, ' / ' ORDER BY p.post_name) AS post_name
              FROM sys_user_dept ud
              LEFT JOIN sys_dept d ON d.tenant_id = ud.tenant_id AND d.dept_id = ud.dept_id
              LEFT JOIN sys_post p ON p.tenant_id = ud.tenant_id AND p.post_id = ud.post_id
              WHERE ud.tenant_id = m.tenant_id AND ud.user_id = u.user_id
            ) org ON TRUE
            LEFT JOIN LATERAL (
              SELECT STRING_AGG(DISTINCT r.role_name, ' / ' ORDER BY r.role_name) AS role_names
              FROM sys_user_role ur JOIN sys_role r ON r.tenant_id = ur.tenant_id AND r.role_id = ur.role_id
              WHERE ur.tenant_id = m.tenant_id AND ur.user_id = u.user_id
            ) roles ON TRUE
            ${ew.customSqlSegment}
            """)
    List<UserDto> queryMemberList(Page<UserDto> page, Integer tenantId, @Param(Constants.WRAPPER) Wrapper<?> wrapper);

    /**
     * 成员选项（未加入），上限20条
     */
    @Select("""
            <script>
            SELECT u.user_id, u.user_name, u.user_account, u.user_avatar FROM sys_user u
            WHERE u.is_delete = 0 AND u.user_status = 1 AND u.user_type &gt; 1
              AND NOT EXISTS (SELECT 1 FROM sys_tenant_user m WHERE m.user_id = u.user_id AND m.tenant_id = #{tenantId} AND m.leave_time IS NULL)
            <if test="keyword != null and keyword != ''">
              AND (u.user_name ILIKE CONCAT('%', #{keyword}, '%') OR u.user_account ILIKE CONCAT('%', #{keyword}, '%'))
            </if>
            ORDER BY u.user_id LIMIT 20
            </script>
            """)
    List<UserNameDto> queryMemberOptions(Integer tenantId, String keyword);

    @Select("select count(*) from sys_user where user_account = #{userAccount}")
    long countByAccount(@Param("userAccount") String userAccount);

    /**
     * 按范围查询接收人
     */
    @Select("""
            <script>
            SELECT u.user_id, u.user_name, u.user_account, u.user_avatar
            FROM sys_user u JOIN sys_tenant_user m ON m.user_id = u.user_id
            WHERE m.tenant_id = #{tenantId} AND m.status = 1 AND m.leave_time IS NULL
              AND u.user_status = 1 AND u.is_delete = 0
              AND u.user_type > #{virtualType}
            <if test="!all">
              AND (FALSE
                <if test="userIds != null and !userIds.isEmpty()">
                  OR u.user_id IN <foreach collection="userIds" item="id" open="(" close=")" separator=",">#{id}</foreach>
                </if>
                <if test="deptIds != null and !deptIds.isEmpty()">
                  OR EXISTS (SELECT 1 FROM sys_user_dept d WHERE d.tenant_id = m.tenant_id AND d.user_id = u.user_id
                    AND d.dept_id IN <foreach collection="deptIds" item="id" open="(" close=")" separator=",">#{id}</foreach>)
                </if>
                <if test="roleIds != null and !roleIds.isEmpty()">
                  OR EXISTS (SELECT 1 FROM sys_user_role r WHERE r.tenant_id = m.tenant_id AND r.user_id = u.user_id
                    AND r.role_id IN <foreach collection="roleIds" item="id" open="(" close=")" separator=",">#{id}</foreach>)
                </if>
              )
            </if>
            ORDER BY u.user_id
            </script>
            """)
    List<UserNameDto> queryRecipients(@Param("tenantId") Integer tenantId, @Param("all") boolean all,
            @Param("userIds") List<Integer> userIds, @Param("deptIds") List<Integer> deptIds,
            @Param("roleIds") List<Integer> roleIds, @Param("virtualType") Integer virtualType);

    /**
     * 查询通讯录成员选项
     */
    @Select("""
            SELECT u.user_id, u.user_name, u.user_account, u.user_avatar, (
              SELECT p.post_name FROM sys_user_dept ud
              JOIN sys_post p ON p.tenant_id = ud.tenant_id AND p.post_id = ud.post_id AND p.post_status = 1
              WHERE ud.tenant_id = m.tenant_id AND ud.user_id = u.user_id
              ORDER BY ud.is_primary DESC, ud.dept_id, ud.post_id LIMIT 1
            ) AS post_name
            FROM sys_user u JOIN sys_tenant_user m ON m.user_id = u.user_id
            WHERE m.tenant_id = #{tenantId} AND m.status = 1 AND m.leave_time IS NULL
              AND u.user_status = 1 AND u.is_delete = 0 AND u.user_type > 1
            ORDER BY u.user_id
            """)
    List<UserNameDto> queryDirectoryUsers(Integer tenantId);

    /**
     * 查询岗位流程候选人
     */
    @Select("""
            SELECT DISTINCT u.user_id, u.user_name, u.user_account, u.user_avatar
            FROM sys_user u
            JOIN sys_user_dept ud ON ud.user_id = u.user_id AND ud.tenant_id = #{tenantId}
            JOIN sys_post p ON p.post_id = ud.post_id AND p.tenant_id = ud.tenant_id
            JOIN sys_tenant_user m ON m.user_id = u.user_id AND m.tenant_id = ud.tenant_id
            WHERE p.post_code = #{postCode} AND p.post_status = 1
              AND u.user_type > 1 AND u.user_status = 1 AND u.is_delete = 0
              AND m.status = 1 AND m.leave_time IS NULL
            ORDER BY u.user_id
            """)
    List<UserNameDto> queryCandidatesByPostCode(@Param("tenantId") Integer tenantId, @Param("postCode") String postCode);

    /**
     * 查询角色成员
     */
    @Select("""
            <script>
            SELECT u.user_id, u.user_name, u.user_account, u.user_avatar, m.user_rank,
              org.dept_name, org.post_name
            FROM sys_user u
            JOIN sys_tenant_user m ON m.user_id = u.user_id AND m.tenant_id = #{tenantId}
            LEFT JOIN sys_user_role ur ON ur.tenant_id = m.tenant_id AND ur.user_id = u.user_id
              AND ur.role_id = #{query.roleId}
            LEFT JOIN LATERAL (
              SELECT STRING_AGG(DISTINCT d.dept_name, ' / ' ORDER BY d.dept_name) AS dept_name,
                STRING_AGG(DISTINCT p.post_name, ' / ' ORDER BY p.post_name) AS post_name
              FROM sys_user_dept ud
              LEFT JOIN sys_dept d ON d.tenant_id = ud.tenant_id AND d.dept_id = ud.dept_id
              LEFT JOIN sys_post p ON p.tenant_id = ud.tenant_id AND p.post_id = ud.post_id
              WHERE ud.tenant_id = m.tenant_id AND ud.user_id = u.user_id
            ) org ON TRUE
            WHERE u.is_delete = 0 AND EXISTS (SELECT 1 FROM sys_role r
              WHERE r.tenant_id = #{tenantId} AND r.role_id = #{query.roleId})
            <choose>
              <when test="granted">AND ur.role_id IS NOT NULL</when>
              <otherwise>AND ur.role_id IS NULL AND u.user_type &gt; 1 AND u.user_status = 1
                AND m.status = 1 AND m.leave_time IS NULL</otherwise>
            </choose>
            <if test="query.keyword != null and query.keyword != ''">
              AND (u.user_name ILIKE CONCAT('%', #{query.keyword}, '%')
                OR u.user_account ILIKE CONCAT('%', #{query.keyword}, '%'))
            </if>
            ORDER BY u.user_id
            </script>
            """)
    List<RoleUserDto> queryRoleMembers(Page<RoleUserDto> page, @Param("tenantId") Integer tenantId,
                                     @Param("query") RoleUserQuery query, @Param("granted") boolean granted);

    /**
     * 部门成员
     */
    @Select("""
            <script>
            SELECT u.user_id, u.user_name, u.user_account, u.user_avatar, u.user_status,
              m.status AS member_status, m.leave_time, m.user_rank, org.post_name, org.is_primary, org.is_leader
            FROM sys_user u JOIN sys_tenant_user m ON m.user_id = u.user_id AND m.tenant_id = #{tenantId}
            LEFT JOIN LATERAL (
              SELECT STRING_AGG(DISTINCT p.post_name, ' / ' ORDER BY p.post_name) AS post_name,
                MAX(ud.is_primary) AS is_primary, MAX(ud.is_leader) AS is_leader, COUNT(*) AS member_count
              FROM sys_user_dept ud LEFT JOIN sys_post p ON p.tenant_id = ud.tenant_id AND p.post_id = ud.post_id
              WHERE ud.tenant_id = m.tenant_id AND ud.user_id = u.user_id AND ud.dept_id = #{query.deptId}
            ) org ON TRUE
            WHERE u.is_delete = 0 AND EXISTS (SELECT 1 FROM sys_dept d WHERE d.tenant_id = #{tenantId} AND d.dept_id = #{query.deptId})
            <choose><when test="joined">AND org.member_count &gt; 0</when>
              <otherwise>AND org.member_count = 0 AND u.user_type &gt; 1 AND u.user_status = 1 AND m.status = 1 AND m.leave_time IS NULL</otherwise></choose>
            <if test="query.keyword != null and query.keyword != ''">
              AND (u.user_name ILIKE CONCAT('%', #{query.keyword}, '%') OR u.user_account ILIKE CONCAT('%', #{query.keyword}, '%') OR u.user_phone LIKE CONCAT('%', #{query.keyword}, '%'))
            </if>
            ORDER BY u.user_id
            </script>
            """)
    List<DeptUserDto> queryDeptMembers(Page<DeptUserDto> page, Integer tenantId, DeptUserQuery query, boolean joined);

    /**
     * 部门流程候选人
     */
    @Select("""
            SELECT DISTINCT u.user_id, u.user_name, u.user_account, u.user_avatar
            FROM sys_user u JOIN sys_tenant_user m ON m.user_id = u.user_id AND m.tenant_id = #{tenantId}
            JOIN sys_user_dept ud ON ud.tenant_id = m.tenant_id AND ud.user_id = u.user_id
            JOIN sys_dept d ON d.tenant_id = ud.tenant_id AND d.dept_id = ud.dept_id
            WHERE d.dept_code = #{deptCode}
              AND u.user_type > 1 AND u.user_status = 1 AND u.is_delete = 0 AND m.status = 1 AND m.leave_time IS NULL
            ORDER BY u.user_id
            """)
    List<UserNameDto> queryCandidatesByDeptCode(Integer tenantId, String deptCode);
}
