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

import com.cowave.hub.admin.domain.rbac.entity.dto.PostNameDto;
import com.cowave.hub.admin.domain.rbac.entity.SysPost;
import com.cowave.hub.admin.domain.rbac.entity.dto.PostDto;
import com.cowave.hub.admin.domain.rbac.entity.query.PostQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface PostRepositoryFacade {

    /**
     * 查询列表
     */
    Page<PostDto> queryList(Integer tenantId, PostQuery query, long pageIndex, long pageSize);

    /**
     * 查询详情
     */
    PostDto queryById(Integer tenantId, Integer postId);

    /**
     * 查询列表
     */
    List<PostDto> queryList(Integer tenantId, PostQuery query);

    /**
     * 查询岗位组织架构
     */
    List<PostDto> queryDiagram(Integer tenantId);

    /**
     * 岗位选项
     */
    List<PostNameDto> queryPostOptions(Integer tenantId, Integer deptId);

    /**
     * 编码冲突
     */
    boolean codeConflict(Integer tenantId, String postCode, Integer excludeId);

    /**
     * ID批量查询岗位名称
     */
    List<SysPost> queryByIds(Integer tenantId, List<Integer> postIds);
}
