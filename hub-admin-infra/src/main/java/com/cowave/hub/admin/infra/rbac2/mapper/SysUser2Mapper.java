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
package com.cowave.hub.admin.infra.rbac2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cowave.hub.admin.domain.rbac2.entity.SysUser;
import com.cowave.hub.admin.domain.rbac2.entity.pto.UserNamePto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface SysUser2Mapper extends BaseMapper<SysUser> {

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
    List<UserNamePto> queryRecipients(@Param("tenantId") Integer tenantId, @Param("all") boolean all,
            @Param("userIds") List<Integer> userIds, @Param("deptIds") List<Integer> deptIds,
            @Param("roleIds") List<Integer> roleIds, @Param("virtualType") Integer virtualType);

    /**
     * 查询通讯录用户选项
     */
    @Select("""
            SELECT u.user_id, u.user_name, u.user_account, u.user_avatar
            FROM sys_user u JOIN sys_tenant_user m ON m.user_id = u.user_id
            WHERE m.tenant_id = #{tenantId} AND m.status = 1 AND m.leave_time IS NULL
              AND u.user_status = 1 AND u.is_delete = 0 AND u.user_type > 1
            ORDER BY u.user_id
            """)
    List<UserNamePto> queryDirectoryUsers(Integer tenantId);

}
