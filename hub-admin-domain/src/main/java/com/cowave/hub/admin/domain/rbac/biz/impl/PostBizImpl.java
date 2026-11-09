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
package com.cowave.hub.admin.domain.rbac.biz.impl;

import com.cowave.hub.admin.domain.rbac.biz.PostBiz;
import com.cowave.hub.admin.domain.rbac.entity.SysPost;
import com.cowave.hub.admin.domain.rbac.entity.SysPostDiagram;
import com.cowave.hub.admin.domain.rbac.entity.dto.PostDto;
import com.cowave.hub.admin.domain.rbac.repository.PostRepository;
import com.cowave.hub.admin.domain.rbac.repository.DeptRepository;
import com.cowave.hub.admin.domain.rbac.repository.UserRepository;
import com.cowave.zoo.framework.access.operation.OperationContext;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static com.cowave.hub.admin.domain.AdminRedisKeys.DEPT_POST_DIAGRAM;
import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class PostBizImpl implements PostBiz {
    private final PostRepository postRepository;
    private final DeptRepository deptRepository;
    private final UserRepository userRepository;

    @CacheEvict(value = DEPT_POST_DIAGRAM, key = "#post.tenantId")
    @Override
    public void create(SysPost post, Integer parentId) {
        validParent(post, parentId);
        HttpAsserts.isFalse(postRepository.codeConflict(post.getTenantId(), post.getPostCode(), null),
                BAD_REQUEST, "{admin.post.code.conflict}");
        postRepository.save(post);
        SysPostDiagram relation = new SysPostDiagram();
        relation.setTenantId(post.getTenantId());
        relation.setPostId(post.getPostId());
        relation.setParentId(parentId);
        postRepository.saveParent(relation);
    }

    @CacheEvict(value = DEPT_POST_DIAGRAM, key = "#tenantId")
    @Override
    public void delete(Integer tenantId, List<Integer> postIds) {
        List<SysPost> posts = postRepository.queryByIds(tenantId, postIds);
        List<Integer> ids = Collections.copyToList(posts, SysPost::getPostId);
        if (ids.isEmpty()) {
            return;
        }
        // 已分配给用户的岗位不能删除，不能通过删除岗位抹掉用户的组织归属。
        long userCount = userRepository.countPostMembers(tenantId, ids);
        HttpAsserts.equals(0L, userCount, BAD_REQUEST, "{admin.post.forbid.user.delete}");
        OperationContext.prepareContent(posts);
        deptRepository.deletePostRelations(tenantId, ids);
        postRepository.deleteRelations(tenantId, ids);
        postRepository.deletePosts(tenantId, ids);
    }

    @CacheEvict(value = DEPT_POST_DIAGRAM, key = "#post.tenantId")
    @Override
    public void update(SysPost post, Integer parentId) {
        PostDto prePost = postRepository.queryById(post.getTenantId(), post.getPostId());
        if (prePost == null) {
            return;
        }
        boolean parentChanged = !Objects.equals(prePost.getParentId(), parentId);
        if (parentChanged) {
            validParent(post, parentId);
        }
        if (!Objects.equals(prePost.getPostCode(), post.getPostCode())) {
            HttpAsserts.isFalse(postRepository.codeConflict(post.getTenantId(), post.getPostCode(), post.getPostId()),
                    BAD_REQUEST, "{admin.post.code.conflict}");
        }
        OperationContext.prepareContent(prePost);
        postRepository.updatePost(post);
        // 上级变化时只替换层级关系，保留其他类型的岗位关系。
        if (parentChanged) {
            postRepository.deleteParent(post.getTenantId(), post.getPostId());
            SysPostDiagram relation = new SysPostDiagram();
            relation.setTenantId(post.getTenantId());
            relation.setPostId(post.getPostId());
            relation.setParentId(parentId);
            postRepository.saveParent(relation);
        }
    }

    @CacheEvict(value = DEPT_POST_DIAGRAM, key = "#post.tenantId")
    @Override
    public void updateStatus(SysPost post) {
        OperationContext.prepareContent(postRepository.queryById(post.getTenantId(), post.getPostId()));
        postRepository.updateStatus(post);
    }

    private void validParent(SysPost post, Integer parentId) {
        HttpAsserts.isFalse(parentId.equals(post.getPostId()), BAD_REQUEST, "{admin.post.tree.cycle}");
        if (parentId == 0) {
            return;
        }
        // 只沿当前租户的层级关系追溯父节点，防止跨租户引用和环形关系。
        Map<Integer, Integer> parents = new HashMap<>();
        for (PostDto node : postRepository.queryDiagram(post.getTenantId())) {
            parents.put(node.getPostId(), node.getParentId());
        }
        HttpAsserts.isTrue(parents.containsKey(parentId), BAD_REQUEST, "{admin.post.parent.invalid}");
        Set<Integer> visited = new HashSet<>();
        Integer ancestor = parentId;
        while (ancestor != null && ancestor != 0) {
            HttpAsserts.isTrue(visited.add(ancestor) && !ancestor.equals(post.getPostId()),
                    BAD_REQUEST, "{admin.post.tree.cycle}");
            ancestor = parents.get(ancestor);
        }
    }
}
