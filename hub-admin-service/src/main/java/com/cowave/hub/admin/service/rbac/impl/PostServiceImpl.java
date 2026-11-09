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
package com.cowave.hub.admin.service.rbac.impl;

import com.cowave.hub.admin.domain.rbac.entity.dto.PostNameDto;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.rbac.biz.PostBiz;
import com.cowave.hub.admin.domain.rbac.entity.SysPost;
import com.cowave.hub.admin.domain.rbac.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac.entity.command.PostCreate;
import com.cowave.hub.admin.domain.rbac.entity.command.PostUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.PostStatusUpdate;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptPostNameDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.PostDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserNameDto;
import com.cowave.hub.admin.domain.rbac.entity.query.PostQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.PostExportVo;
import com.cowave.hub.admin.domain.rbac.repository.facade.PostRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.repository.facade.DeptRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.repository.facade.UserRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.repository.facade.TenantRepositoryFacade;
import com.cowave.hub.admin.service.rbac.PostService;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {
    private final PostBiz postBiz;
    private final PostRepositoryFacade postRepositoryFacade;
    private final DeptRepositoryFacade deptRepositoryFacade;
    private final UserRepositoryFacade userRepositoryFacade;
    private final TenantRepositoryFacade tenantRepositoryFacade;

    @Override
    public Page<PostDto> list(PostQuery query, long pageIndex, long pageSize) {
        return postRepositoryFacade.queryList(Access.tenantId(), query, pageIndex, pageSize);
    }

    @Override
    public PostDto info(Integer postId) {
        return postRepositoryFacade.queryById(Access.tenantId(), postId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void create(PostCreate postCreate) {
        SysPost post = postCreate.newPost();
        post.setTenantId(Access.tenantId());
        postBiz.create(post, postCreate.getParentId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Integer> postIds) {
        postBiz.delete(Access.tenantId(), postIds);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(PostUpdate postUpdate) {
        SysPost post = postUpdate.newPost();
        post.setTenantId(Access.tenantId());
        post.setUpdateBy(Access.userAccount());
        post.setUpdateTime(Access.accessTime());
        postBiz.update(post, postUpdate.getParentId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateStatus(PostStatusUpdate statusUpdate) {
        SysPost post = new SysPost();
        post.setTenantId(Access.tenantId());
        post.setPostId(statusUpdate.getPostId());
        post.setPostStatus(statusUpdate.getPostStatus());
        post.setUpdateBy(Access.userAccount());
        post.setUpdateTime(Access.accessTime());
        postBiz.updateStatus(post);
    }

    @Override
    public List<PostExportVo> export(PostQuery query) {
        return Collections.copyToList(postRepositoryFacade.queryList(Access.tenantId(), query), PostExportVo::fromPost);
    }

    @Override
    public Tree<Integer> tree() {
        Integer tenantId = Access.tenantId();
        List<PostDto> posts = postRepositoryFacade.queryDiagram(tenantId);
        SysTenant tenant = tenantRepositoryFacade.queryById(tenantId);
        // 无上级关系的岗位按根节点展示，删除上级不连带删除仍保留的下级岗位。
        Tree<Integer> root = new Tree<>();
        root.setId(0);
        root.setParentId(-1);
        root.setName(tenant.getTenantName());
        root.setChildren(TreeUtil.build(posts, 0, (post, node) -> {
            node.setId(post.getPostId());
            node.setParentId(post.getParentId());
            node.setName(post.getPostName());
            node.setWeight(post.getPostLevel());
            node.put("postCode", post.getPostCode());
            node.put("postType", post.getPostType());
            node.put("postStatus", post.getPostStatus());
        }));
        return root;
    }

    @Override
    public Tree<Integer> getDiagram() {
        return tree();
    }

    @Override
    public List<PostNameDto> queryPostOptions(Integer deptId) {
        return postRepositoryFacade.queryPostOptions(Access.tenantId(), deptId);
    }

    @Override
    public List<UserNameDto> getCandidatesByCode(String postCode) {
        return userRepositoryFacade.queryCandidatesByPostCode(Access.tenantId(), postCode);
    }

    @Override
    public String getNameById(Integer postId) {
        List<SysPost> posts = postRepositoryFacade.queryByIds(Access.tenantId(), List.of(postId));
        return posts.isEmpty() ? null : posts.get(0).getPostName();
    }

    @Override
    public List<String> getNameOfDeptPost(List<String> deptPosts) {
        List<DeptPostNameDto> names = deptRepositoryFacade.queryDeptPostNames(Access.tenantId(), deptPosts);
        Map<String, String> nameMap = new HashMap<>();
        for (DeptPostNameDto name : names) {
            nameMap.put(name.getDeptPost(), name.getName());
        }
        return Collections.copyToList(deptPosts, nameMap::get);
    }
}
