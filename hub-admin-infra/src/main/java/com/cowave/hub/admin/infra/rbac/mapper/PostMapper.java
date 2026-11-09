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
import com.cowave.hub.admin.domain.rbac.entity.SysPost;
import com.cowave.hub.admin.domain.rbac.entity.dto.PostDto;
import com.cowave.hub.admin.domain.rbac.entity.query.PostQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface PostMapper extends BaseMapper<SysPost> {

    /**
     * 查询列表
     */
    @Select("""
            <script>
            SELECT p.*, COALESCE(d.parent_id, 0) AS parent_id, parent.post_name AS parent_name
            FROM sys_post p
            LEFT JOIN sys_post_diagram d ON d.tenant_id = p.tenant_id AND d.post_id = p.post_id
              AND d.relation_type = 'hierarchy'
            LEFT JOIN sys_post parent ON parent.tenant_id = p.tenant_id AND parent.post_id = d.parent_id
            WHERE p.tenant_id = #{tenantId}
            <if test="query.deptId != null">
              AND EXISTS (SELECT 1 FROM sys_dept_post dp WHERE dp.tenant_id = p.tenant_id
                AND dp.post_id = p.post_id AND dp.dept_id = #{query.deptId})
            </if>
            <if test="query.keyword != null and query.keyword != ''">
              AND (p.post_name ILIKE CONCAT('%', #{query.keyword}, '%')
                OR p.post_code ILIKE CONCAT('%', #{query.keyword}, '%'))
            </if>
            <if test="query.postType != null and query.postType != ''">AND p.post_type = #{query.postType}</if>
            <if test="query.postStatus != null">AND p.post_status = #{query.postStatus.val}</if>
            ORDER BY p.post_level, p.post_id
            </script>
            """)
    List<PostDto> queryList(Page<PostDto> page, @Param("tenantId") Integer tenantId, @Param("query") PostQuery query);

    /**
     * 查询详情
     */
    @Select("""
            SELECT p.*, COALESCE(d.parent_id, 0) AS parent_id, parent.post_name AS parent_name
            FROM sys_post p
            LEFT JOIN sys_post_diagram d ON d.tenant_id = p.tenant_id AND d.post_id = p.post_id
              AND d.relation_type = 'hierarchy'
            LEFT JOIN sys_post parent ON parent.tenant_id = p.tenant_id AND parent.post_id = d.parent_id
            WHERE p.tenant_id = #{tenantId} AND p.post_id = #{postId}
            """)
    PostDto queryById(@Param("tenantId") Integer tenantId, @Param("postId") Integer postId);
}
