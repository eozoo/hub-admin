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
import com.cowave.hub.admin.domain.rbac.entity.SysUserDept;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Insert;
import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface UserDeptMapper extends BaseMapper<SysUserDept> {

    /**
     * 添加部门成员
     */
    @Insert("""
            <script>
            INSERT INTO sys_user_dept(tenant_id, user_id, dept_id, post_id)
            SELECT #{tenantId}, selected.user_id, #{deptId}, selected.post_id
            FROM (VALUES <foreach collection="memberships" item="membership" separator=",">
              (CAST(#{membership.userId} AS integer), CAST(#{membership.postId} AS integer))
            </foreach>) selected(user_id, post_id)
            WHERE NOT EXISTS (SELECT 1 FROM sys_user_dept pre
              WHERE pre.tenant_id = #{tenantId} AND pre.dept_id = #{deptId} AND pre.user_id = selected.user_id)
            ON CONFLICT (tenant_id, user_id, dept_id, post_id) DO NOTHING
            </script>
            """)
    void addDeptMembers(Integer tenantId, Integer deptId, List<SysUserDept> memberships);

    /**
     * 保留无岗位部门关系
     */
    @Insert("""
            <script>
            INSERT INTO sys_user_dept(tenant_id, user_id, dept_id, post_id, is_primary, is_leader)
            SELECT ud.tenant_id, ud.user_id, ud.dept_id, -1, MAX(ud.is_primary), MAX(ud.is_leader)
            FROM sys_user_dept ud WHERE ud.tenant_id = #{tenantId} AND ud.dept_id = #{deptId}
              AND ud.post_id IN <foreach collection="postIds" item="id" open="(" close=")" separator=",">#{id}</foreach>
              AND NOT EXISTS (SELECT 1 FROM sys_user_dept other WHERE other.tenant_id = ud.tenant_id
                AND other.user_id = ud.user_id AND other.dept_id = ud.dept_id AND other.post_id NOT IN
                <foreach collection="postIds" item="id" open="(" close=")" separator=",">#{id}</foreach>)
            GROUP BY ud.tenant_id, ud.user_id, ud.dept_id
            ON CONFLICT (tenant_id, user_id, dept_id, post_id) DO NOTHING
            </script>
            """)
    void preserveDeptMembers(Integer tenantId, Integer deptId, List<Integer> postIds);
}
