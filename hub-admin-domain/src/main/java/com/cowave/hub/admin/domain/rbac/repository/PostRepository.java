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
import com.cowave.hub.admin.domain.rbac.entity.SysPost;
import com.cowave.hub.admin.domain.rbac.entity.SysPostDiagram;
import com.cowave.hub.admin.domain.rbac.repository.facade.PostRepositoryFacade;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface PostRepository extends PostRepositoryFacade, IService<SysPost> {

    /**
     * 保存上级岗位关系
     */
    void saveParent(SysPostDiagram relation);

    /**
     * 清除上级岗位关系
     */
    void deleteParent(Integer tenantId, Integer postId);

    /**
     * 删除岗位关系
     */
    void deleteRelations(Integer tenantId, List<Integer> postIds);

    /**
     * 删除岗位
     */
    void deletePosts(Integer tenantId, List<Integer> postIds);

    /**
     * 修改
     */
    void updatePost(SysPost post);

    /**
     * 修改状态
     */
    void updateStatus(SysPost post);
}
