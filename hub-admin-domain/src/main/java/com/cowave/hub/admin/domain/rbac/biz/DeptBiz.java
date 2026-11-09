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
package com.cowave.hub.admin.domain.rbac.biz;

import com.cowave.hub.admin.domain.rbac.entity.SysDept;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptMemberAssign;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptMemberUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptPostAssign;

import java.util.List;
import java.util.Set;

/**
 * @author shanhuiming
 */
public interface DeptBiz {

    /**
     * 新增
     */
    void create(SysDept dept, Set<Integer> parentIds);

    /**
     * 删除
     */
    void delete(Integer tenantId, List<Integer> deptIds);

    /**
     * 修改
     */
    void update(SysDept dept, Set<Integer> parentIds);

    /**
     * 添加部门岗位
     */
    void addPosts(Integer tenantId, DeptPostAssign postAssign);

    /**
     * 移除部门岗位
     */
    void removePosts(Integer tenantId, Integer deptId, List<Integer> postIds);

    /**
     * 添加部门成员
     */
    void addMembers(Integer tenantId, DeptMemberAssign memberAssign);

    /**
     * 修改部门负责人
     */
    void updateMember(Integer tenantId, DeptMemberUpdate memberUpdate);

    /**
     * 移除部门成员
     */
    void removeMembers(Integer tenantId, Integer deptId, List<Integer> userIds);

}
