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
package com.cowave.hub.admin.infra.rbac.dao;

import com.cowave.hub.admin.domain.rbac.entity.dto.PostNameDto;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.rbac.entity.SysPost;
import com.cowave.hub.admin.domain.rbac.entity.SysPostDiagram;
import com.cowave.hub.admin.domain.rbac.entity.dto.PostDto;
import com.cowave.hub.admin.domain.rbac.entity.query.PostQuery;
import com.cowave.hub.admin.domain.rbac.repository.PostRepository;
import com.cowave.hub.admin.infra.rbac.mapper.PostMapper;
import com.cowave.hub.admin.infra.rbac.mapper.PostDiagramMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import java.util.List;
import com.cowave.zoo.tools.Collections;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class PostDao extends ServiceImpl<PostMapper, SysPost> implements PostRepository {
    private final PostDiagramMapper postDiagramMapper;

    @Override
    public Page<PostDto> queryList(Integer tenantId, PostQuery query, long pageIndex, long pageSize) {
        Page<PostDto> page = new Page<>(pageIndex, pageSize);
        page.setRecords(baseMapper.queryList(page, tenantId, query));
        return page;
    }

    @Override
    public PostDto queryById(Integer tenantId, Integer postId) {
        return baseMapper.queryById(tenantId, postId);
    }

    @Override
    public List<PostDto> queryList(Integer tenantId, PostQuery query) {
        return baseMapper.queryList(null, tenantId, query);
    }

    @Override
    public List<PostDto> queryDiagram(Integer tenantId) {
        return baseMapper.queryList(null, tenantId, new PostQuery());
    }

    @Override
    public List<PostNameDto> queryPostOptions(Integer tenantId, Integer deptId) {
        return Collections.copyToList(lambdaQuery().select(SysPost::getPostId, SysPost::getPostName)
                .eq(SysPost::getTenantId, tenantId)
                .exists("SELECT 1 FROM sys_dept_post dp WHERE dp.tenant_id = {0} AND dp.dept_id = {1} AND dp.post_id = sys_post.post_id", tenantId, deptId)
                .orderByAsc(SysPost::getPostId).list(), PostNameDto::fromPost);
    }

    @Override
    public boolean codeConflict(Integer tenantId, String postCode, Integer excludeId) {
        return lambdaQuery().eq(SysPost::getTenantId, tenantId).eq(SysPost::getPostCode, postCode)
                .ne(excludeId != null, SysPost::getPostId, excludeId).exists();
    }

    @Override
    public void saveParent(SysPostDiagram relation) {
        postDiagramMapper.insert(relation);
    }

    @Override
    public void deleteParent(Integer tenantId, Integer postId) {
        postDiagramMapper.delete(new LambdaQueryWrapper<SysPostDiagram>()
                .eq(SysPostDiagram::getTenantId, tenantId).eq(SysPostDiagram::getPostId, postId)
                .eq(SysPostDiagram::getRelationType, "hierarchy"));
    }

    @Override
    public void deleteRelations(Integer tenantId, List<Integer> postIds) {
        postDiagramMapper.delete(new LambdaQueryWrapper<SysPostDiagram>().eq(SysPostDiagram::getTenantId, tenantId)
                .and(query -> query.in(SysPostDiagram::getPostId, postIds).or().in(SysPostDiagram::getParentId, postIds)));
    }

    @Override
    public void deletePosts(Integer tenantId, List<Integer> postIds) {
        lambdaUpdate().eq(SysPost::getTenantId, tenantId).in(SysPost::getPostId, postIds).remove();
    }

    @Override
    public void updatePost(SysPost post) {
        lambdaUpdate().eq(SysPost::getTenantId, post.getTenantId()).eq(SysPost::getPostId, post.getPostId())
                .set(SysPost::getPostCode, post.getPostCode()).set(SysPost::getPostName, post.getPostName())
                .set(SysPost::getPostType, post.getPostType()).set(SysPost::getPostLevel, post.getPostLevel())
                .set(SysPost::getRemark, post.getRemark()).set(SysPost::getUpdateBy, post.getUpdateBy())
                .set(SysPost::getUpdateTime, post.getUpdateTime()).update();
    }

    @Override
    public void updateStatus(SysPost post) {
        lambdaUpdate().eq(SysPost::getTenantId, post.getTenantId()).eq(SysPost::getPostId, post.getPostId())
                .set(SysPost::getPostStatus, post.getPostStatus()).set(SysPost::getUpdateBy, post.getUpdateBy())
                .set(SysPost::getUpdateTime, post.getUpdateTime()).update();
    }

    @Override
    public List<SysPost> queryByIds(Integer tenantId, List<Integer> postIds) {
        return postIds.isEmpty() ? List.of() : lambdaQuery().select(SysPost::getPostId, SysPost::getPostName)
                .eq(SysPost::getTenantId, tenantId).in(SysPost::getPostId, postIds).list();
    }
}
