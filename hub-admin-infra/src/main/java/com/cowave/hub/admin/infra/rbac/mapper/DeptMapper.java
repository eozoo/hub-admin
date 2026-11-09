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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.rbac.entity.SysDept;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptPostNameDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptPostDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserDeptDto;
import com.cowave.hub.admin.domain.rbac.entity.query.DeptPostQuery;
import com.cowave.hub.admin.domain.rbac.entity.query.DeptQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface DeptMapper extends BaseMapper<SysDept> {

    /**
     * 列表
     */
    @Select("""
            <script>
            SELECT d.*, (SELECT STRING_AGG(DISTINCT u.user_name, ' / ' ORDER BY u.user_name)
              FROM sys_user_dept ud JOIN sys_user u ON u.user_id = ud.user_id AND u.is_delete = 0
              WHERE ud.tenant_id = d.tenant_id AND ud.dept_id = d.dept_id AND ud.is_leader = 1) AS leader_names
            FROM sys_dept d WHERE d.tenant_id = #{tenantId}
            <if test="query.keyword != null and query.keyword != ''">
              AND (d.dept_name ILIKE CONCAT('%', #{query.keyword}, '%') OR d.dept_code ILIKE CONCAT('%', #{query.keyword}, '%'))
            </if>
            ORDER BY d.dept_id
            </script>
            """)
    List<DeptDto> queryList(Integer tenantId, DeptQuery query);

    /**
     * 部门岗位
     */
    @Select("""
            <script>
            SELECT p.*, dp.is_default FROM sys_post p
            LEFT JOIN sys_dept_post dp ON dp.tenant_id = p.tenant_id AND dp.post_id = p.post_id AND dp.dept_id = #{query.deptId}
            WHERE p.tenant_id = #{tenantId} AND EXISTS (SELECT 1 FROM sys_dept d
              WHERE d.tenant_id = #{tenantId} AND d.dept_id = #{query.deptId})
            <choose><when test="configured">AND dp.post_id IS NOT NULL</when>
              <otherwise>AND dp.post_id IS NULL AND p.post_status = 1</otherwise></choose>
            <if test="query.keyword != null and query.keyword != ''">
              AND (p.post_name ILIKE CONCAT('%', #{query.keyword}, '%') OR p.post_code ILIKE CONCAT('%', #{query.keyword}, '%'))
            </if>
            <if test="query.postType != null and query.postType != ''">
              AND p.post_type = #{query.postType}
            </if>
            ORDER BY p.post_id
            </script>
            """)
    List<DeptPostDto> queryPosts(Page<DeptPostDto> page, Integer tenantId, DeptPostQuery query, boolean configured);

    /**
     * 查询用户部门及关联岗位 ID
     */
    @Select("""
            select distinct d.dept_name, ud.post_id
            from sys_user_dept ud
            join sys_dept d on d.tenant_id = ud.tenant_id and d.dept_id = ud.dept_id
            where ud.tenant_id = #{tenantId} and ud.user_id = #{userId}
            order by d.dept_name, ud.post_id
            """)
    List<UserDeptDto> selectUserDepts(@Param("tenantId") Integer tenantId, @Param("userId") Integer userId);

    /**
     * 查询部门岗位名称
     */
    @Select("""
            <script>
            SELECT CONCAT(d.dept_id, '-', p.post_id) AS dept_post, CONCAT(d.dept_name, '/', p.post_name) AS name
            FROM sys_dept d
            JOIN sys_post p ON p.tenant_id = d.tenant_id
            WHERE d.tenant_id = #{tenantId} AND CONCAT(d.dept_id, '-', p.post_id) IN
            <foreach collection="deptPosts" item="key" open="(" separator="," close=")">#{key}</foreach>
            </script>
            """)
    List<DeptPostNameDto> queryDeptPostNames(@Param("tenantId") Integer tenantId, @Param("deptPosts") List<String> deptPosts);
}
