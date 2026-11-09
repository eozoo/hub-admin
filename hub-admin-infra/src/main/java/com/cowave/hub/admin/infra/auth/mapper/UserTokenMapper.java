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
package com.cowave.hub.admin.infra.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cowave.hub.admin.domain.auth.entity.SysUserToken;
import com.cowave.hub.admin.domain.auth.entity.dto.ScopeTokenDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface UserTokenMapper extends BaseMapper<SysUserToken> {

    /**
     * 数据范围引用
     */
    @Select("""
            SELECT t.token_id, t.token_name, t.permission_changed, u.user_name, tm.permit
            FROM sys_user_token_menu tm
            JOIN sys_user_token t ON t.tenant_id = tm.tenant_id AND t.token_id = tm.token_id
            LEFT JOIN sys_user u ON u.user_id = t.user_id
            WHERE tm.tenant_id = #{tenantId} AND tm.scope_id = #{scopeId}
            ORDER BY t.token_id, tm.permit
            """)
    List<ScopeTokenDto> queryScopeReferences(Integer tenantId, Integer scopeId);

    /**
     * 标记数据范围变更
     */
    @Update("""
            <script>
            UPDATE sys_user_token t SET permission_changed = 1
            WHERE t.tenant_id = #{tenantId} AND t.permission_changed = 0
              AND EXISTS (SELECT 1 FROM sys_user_token_menu tm
                WHERE tm.tenant_id = t.tenant_id AND tm.token_id = t.token_id AND tm.scope_id IN
                <foreach collection="scopeIds" item="id" open="(" separator="," close=")">#{id}</foreach>)
            </script>
            """)
    void markScopeChanged(Integer tenantId, List<Integer> scopeIds);
}
