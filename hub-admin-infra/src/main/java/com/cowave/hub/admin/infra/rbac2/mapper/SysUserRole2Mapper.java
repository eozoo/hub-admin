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
import com.cowave.hub.admin.domain.rbac2.entity.SysUserRole;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface SysUserRole2Mapper extends BaseMapper<SysUserRole> {

    /**
     * 重复授予幂等处理
     */
    @Insert("""
            insert into sys_user_role (tenant_id, user_id, role_id, grant_type, granted_by, granted_time)
            values (#{tenantId}, #{userId}, #{roleId}, #{grantType}, #{grantedBy}, #{grantedTime})
            on conflict do nothing
            """)
    void grantRole(SysUserRole userRole);

    /**
     * 撤销目标租户内指定用户的角色
     */
    @Delete("""
            <script>
            delete from sys_user_role where tenant_id = #{tenantId} and role_id = #{roleId}
            and user_id in
            <foreach collection="userIds" item="userId" open="(" separator="," close=")">
                #{userId}
            </foreach>
            </script>
            """)
    void removeRoles(@Param("tenantId") Integer tenantId, @Param("roleId") Integer roleId,
                     @Param("userIds") List<Integer> userIds);

}
