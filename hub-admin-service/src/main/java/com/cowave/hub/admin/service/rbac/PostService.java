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
package com.cowave.hub.admin.service.rbac;

import com.cowave.hub.admin.domain.rbac.entity.dto.PostNameDto;
import cn.hutool.core.lang.tree.Tree;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.rbac.entity.command.PostCreate;
import com.cowave.hub.admin.domain.rbac.entity.command.PostUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.PostStatusUpdate;
import com.cowave.hub.admin.domain.rbac.entity.dto.PostDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserNameDto;
import com.cowave.hub.admin.domain.rbac.entity.query.PostQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.PostExportVo;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface PostService {

    /**
     * 列表
     */
    Page<PostDto> list(PostQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    PostDto info(Integer postId);

    /**
     * 新增
     */
    void create(PostCreate postCreate);

    /**
     * 删除
     */
    void delete(List<Integer> postIds);

    /**
     * 修改
     */
    void update(PostUpdate postUpdate);

    /**
     * 修改状态
     */
    void updateStatus(PostStatusUpdate statusUpdate);

    /**
     * 导出
     */
    List<PostExportVo> export(PostQuery query);

    /**
     * 岗位树
     */
    Tree<Integer> tree();

    /**
     * 岗位组织架构
     */
    Tree<Integer> getDiagram();

    /**
     * 岗位选项
     */
    List<PostNameDto> queryPostOptions(Integer deptId);

    /**
     * 岗位流程候选人
     */
    List<UserNameDto> getCandidatesByCode(String postCode);

    /**
     * 岗位名称
     */
    String getNameById(Integer postId);

    /**
     * 部门岗位名称
     */
    List<String> getNameOfDeptPost(List<String> deptPosts);
}
