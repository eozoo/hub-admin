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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysAttach;
import com.cowave.hub.admin.domain.sys.entity.pto.AttachPto;
import com.cowave.hub.admin.domain.sys.entity.query.AttachQuery;
import com.cowave.hub.admin.domain.sys.enums.AttachType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface SysAttachMapper extends BaseMapper<SysAttach> {

    /**
     * 查询存在公开有效关联的图片
     */
    @Select("""
            select a.* from sys_attach a
            where a.md5 = #{md5} and a.content_type like 'image/%'
              and exists (select 1 from sys_attach_owner o
                          where o.attach_id = a.attach_id and o.is_deleted = 0 and o.is_private = 0)
            order by a.attach_id limit 1
            """)
    SysAttach queryPublicImageByMd5(String md5);

    /**
     * 查询租户有效附件关联及文件信息
     */
    @Select("""
            select o.id, o.access_key, a.attach_id, a.file_type, a.content_type, a.attach_size, a.attach_path,
            a.storage_type, a.bucket_name, a.md5,
            o.tenant_id, o.owner_module, o.owner_id, o.attach_type,
            o.attach_name, o.is_private, o.sort, o.is_deleted, o.expire_time,
            o.create_by, o.create_time, o.update_by, o.update_time
            from sys_attach_owner o join sys_attach a on a.attach_id = o.attach_id
            where o.tenant_id = #{tenantId} and o.id = #{id} and o.is_deleted = 0
            order by o.create_time desc, o.id desc limit 1
            """)
    AttachPto queryById(@Param("tenantId") Integer tenantId, @Param("id") Long id);

    /**
     * 批量查询租户的有效业务附件
     */
    @Select("""
            <script>
            select o.id, o.access_key, a.attach_id, a.file_type, a.content_type, a.attach_size, a.attach_path,
            a.storage_type, a.bucket_name, a.md5,
            o.tenant_id, o.owner_module, o.owner_id, o.attach_type,
            o.attach_name, o.is_private, o.sort, o.is_deleted, o.expire_time,
            o.create_by, o.create_time, o.update_by, o.update_time
            from sys_attach_owner o join sys_attach a on a.attach_id = o.attach_id
            where o.tenant_id = #{tenantId} and o.is_deleted = 0 and o.id in
            <foreach collection="ids" item="id" open="(" separator="," close=")">#{id}</foreach>
            </script>
            """)
    List<AttachPto> queryByIds(@Param("tenantId") Integer tenantId, @Param("ids") List<Long> ids);

    /**
     * 租户附件关联分页
     */
    @Select("""
            <script>
            select o.id, o.access_key, a.attach_id, a.file_type, a.content_type, a.attach_size, a.attach_path,
            a.storage_type, a.bucket_name, a.md5,
            o.tenant_id, o.owner_module, o.owner_id, o.attach_type,
            o.attach_name, o.is_private, o.sort, o.is_deleted, o.expire_time,
            o.create_by, o.create_time, o.update_by, o.update_time
            from sys_attach_owner o join sys_attach a on a.attach_id = o.attach_id
            where o.tenant_id = #{tenantId} and o.is_deleted = 0
            <if test="query.ownerId != null">and o.owner_id = #{query.ownerId}</if>
            <if test="query.ownerModule != null">and o.owner_module = #{query.ownerModule}</if>
            <if test="query.attachType != null">and o.attach_type = #{query.attachType}</if>
            <if test="query.beginTime != null">and o.create_time &gt;= #{query.beginTime}</if>
            <if test="query.endTime != null">and o.create_time &lt;= #{query.endTime}</if>
            order by o.create_time desc, o.id desc
            </script>
            """)
    Page<AttachPto> queryList(Page<AttachPto> page,
                              @Param("tenantId") Integer tenantId, @Param("query") AttachQuery query);

    /**
     * 批量查询宿主有效附件
     */
    @Select("""
            <script>
            select o.id, o.access_key, a.attach_id, a.file_type, a.content_type, a.attach_size, a.attach_path,
            a.storage_type, a.bucket_name, a.md5,
            o.tenant_id, o.owner_module, o.owner_id, o.attach_type,
            o.attach_name, o.is_private, o.sort, o.is_deleted, o.expire_time,
            o.create_by, o.create_time, o.update_by, o.update_time
            from sys_attach_owner o join sys_attach a on a.attach_id = o.attach_id
            where o.is_deleted = 0 and o.owner_module = #{ownerModule}
              and o.owner_id in
            <foreach collection="ownerIds" item="ownerId" open="(" separator="," close=")">#{ownerId}</foreach>
            <if test="attachType != null">and o.attach_type = #{attachType}</if>
            order by o.create_time desc, o.id desc
            </script>
            """)
    List<AttachPto> queryByOwners(@Param("ownerIds") List<String> ownerIds,
                                  @Param("ownerModule") String ownerModule, @Param("attachType") AttachType attachType);

    /**
     * 查询宿主最新有效附件
     */
    @Select("""
            select o.id, o.access_key, a.attach_id, a.file_type, a.content_type, a.attach_size, a.attach_path,
            a.storage_type, a.bucket_name, a.md5,
            o.tenant_id, o.owner_module, o.owner_id, o.attach_type,
            o.attach_name, o.is_private, o.sort, o.is_deleted, o.expire_time,
            o.create_by, o.create_time, o.update_by, o.update_time
            from sys_attach_owner o join sys_attach a on a.attach_id = o.attach_id
            where o.is_deleted = 0 and o.owner_module = #{ownerModule} and o.owner_id = #{ownerId}
              and o.attach_type = #{attachType}
            order by o.create_time desc, o.id desc limit 1
            """)
    AttachPto queryLatestByOwner(@Param("ownerId") String ownerId,
                                 @Param("ownerModule") String ownerModule, @Param("attachType") AttachType attachType);

    /**
     * 删除无引用附件，返回已删除的文件信息
     */
    @Select(value = """
            <script>
            DELETE FROM sys_attach a
            WHERE a.attach_id IN
              <foreach collection="attachIds" item="id" open="(" separator="," close=")">#{id}</foreach>
              AND NOT EXISTS (SELECT 1 FROM sys_attach_owner o WHERE o.attach_id = a.attach_id)
            RETURNING a.*
            </script>
            """, affectData = true)
    List<SysAttach> removeUnreferenced(@Param("attachIds") List<Long> attachIds);
}
