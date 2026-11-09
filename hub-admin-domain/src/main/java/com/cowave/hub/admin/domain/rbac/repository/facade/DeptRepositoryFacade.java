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
package com.cowave.hub.admin.domain.rbac.repository.facade;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.rbac.entity.SysDept;
import com.cowave.hub.admin.domain.rbac.entity.SysDeptDiagram;
import com.cowave.hub.admin.domain.rbac.entity.SysDeptPost;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptNameDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptPostNameDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptPostDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserDeptDto;
import com.cowave.hub.admin.domain.rbac.entity.query.DeptPostQuery;
import com.cowave.hub.admin.domain.rbac.entity.query.DeptQuery;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface DeptRepositoryFacade {

    /**
     * 列表
     */
    List<DeptDto> queryList(Integer tenantId, DeptQuery query);

    /**
     * 详情
     */
    DeptDto queryById(Integer tenantId, Integer deptId);

    /**
     * 部门岗位
     */
    Page<DeptPostDto> queryPosts(Integer tenantId, DeptPostQuery query, boolean configured, long pageIndex, long pageSize);

    /**
     * 编码冲突
     */
    boolean codeConflict(Integer tenantId, String deptCode, Integer excludeId);

    /**
     * 部门是否存在
     */
    boolean exists(Integer tenantId, Integer deptId);

    /**
     * 按id查询部门
     */
    List<SysDept> queryByIds(Integer tenantId, List<Integer> ids);

    /**
     * 查询已配置岗位
     */
    List<SysDeptPost> queryPostRelations(Integer tenantId, Integer deptId);

    /**
     * 查询用户部门及岗位
     */
    List<UserDeptDto> queryUserDepts(Integer tenantId, Integer userId);

    /**
     * 查询可选部门
     */
    List<DeptNameDto> queryDeptOptions(Integer tenantId);

    /**
     * 按id查询名称
     */
    List<DeptNameDto> queryDeptOptions(Integer tenantId, List<Integer> ids);

    /**
     * 查询部门行政隶属关系
     */
    List<SysDeptDiagram> queryDeptParents(Integer tenantId);

    /**
     * 查询部门岗位名称
     */
    List<DeptPostNameDto> queryDeptPostNames(Integer tenantId, List<String> deptPosts);

    /**
     * 查询部门岗位关系
     */
    List<SysDeptPost> queryPostRelations(Integer tenantId);
}
