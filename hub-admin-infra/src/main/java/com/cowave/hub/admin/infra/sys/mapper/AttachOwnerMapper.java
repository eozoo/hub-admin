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
package com.cowave.hub.admin.infra.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cowave.hub.admin.domain.sys.entity.SysAttachOwner;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface AttachOwnerMapper extends BaseMapper<SysAttachOwner> {

    /**
     * 物理删除指定宿主附件关联
     */
    @Delete("""
            <script>
            DELETE FROM sys_attach_owner
            WHERE tenant_id = #{tenantId} AND owner_id = #{ownerId} AND owner_module = #{ownerModule}
              AND id IN
              <foreach collection="ids" item="id" open="(" separator="," close=")">#{id}</foreach>
            </script>
            """)
    void removeOwners(@Param("tenantId") Integer tenantId, @Param("ownerId") String ownerId,
                      @Param("ownerModule") String ownerModule, @Param("ids") List<Long> ids);
}
