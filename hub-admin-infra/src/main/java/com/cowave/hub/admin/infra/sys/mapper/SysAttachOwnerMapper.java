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
public interface SysAttachOwnerMapper extends BaseMapper<SysAttachOwner> {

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
