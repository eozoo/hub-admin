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
import com.cowave.hub.admin.domain.rbac.entity.SysUserDiagram;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface UserDiagramMapper extends BaseMapper<SysUserDiagram> {

    /**
     * 查询当前租户汇报对象名称
     */
    @Select("""
            select distinct u.user_name
            from sys_user_diagram diagram
            join sys_user u on u.user_id = diagram.parent_id and u.is_delete = 0
            where diagram.tenant_id = #{tenantId} and diagram.user_id = #{userId}
            order by u.user_name
            """)
    List<String> selectParentNames(@Param("tenantId") Integer tenantId,
                                   @Param("userId") Integer userId);
}
