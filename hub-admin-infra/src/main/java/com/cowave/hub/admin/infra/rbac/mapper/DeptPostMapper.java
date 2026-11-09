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
import com.cowave.hub.admin.domain.rbac.entity.SysDeptPost;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface DeptPostMapper extends BaseMapper<SysDeptPost> {

    /**
     * 保存岗位
     */
    @Insert("""
            <script>
            INSERT INTO sys_dept_post(tenant_id, dept_id, post_id) VALUES
            <foreach collection="postIds" item="id" separator=",">(#{tenantId}, #{deptId}, #{id})</foreach>
            ON CONFLICT (dept_id, post_id) DO NOTHING
            </script>
            """)
    void savePosts(Integer tenantId, Integer deptId, List<Integer> postIds);

}
