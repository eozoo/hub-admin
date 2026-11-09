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
package com.cowave.hub.admin.domain.rbac.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.rbac.entity.SysDept;
import com.cowave.hub.admin.domain.rbac.entity.SysDeptDiagram;
import com.cowave.hub.admin.domain.rbac.repository.facade.DeptRepositoryFacade;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface DeptRepository extends DeptRepositoryFacade, IService<SysDept> {

    /**
     * 删除
     */
    void delete(Integer tenantId, List<Integer> ids);

    /**
     * 修改
     */
    void updateDept(SysDept dept);

    /**
     * 保存上级关系
     */
    void saveParents(List<SysDeptDiagram> relations);

    /**
     * 删除行政上级关系
     */
    void deleteParents(Integer tenantId, List<Integer> ids);

    /**
     * 删除部门全部关系
     */
    void deleteRelations(Integer tenantId, List<Integer> ids);

    /**
     * 保存岗位
     */
    void savePosts(Integer tenantId, Integer deptId, List<Integer> postIds);

    /**
     * 清除默认岗位
     */
    void clearDefaultPost(Integer tenantId, Integer deptId);

    /**
     * 设置默认岗位
     */
    void updateDefaultPost(Integer tenantId, Integer deptId, Integer postId);

    /**
     * 移除岗位，postIds为空时清理部门全部岗位
     */
    void removePosts(Integer tenantId, List<Integer> deptIds, List<Integer> postIds);

    /**
     * 删除岗位与部门的关联
     */
    void deletePostRelations(Integer tenantId, List<Integer> postIds);
}
