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

import cn.hutool.core.lang.tree.Tree;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptCreate;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptMemberAssign;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptMemberUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptPostAssign;
import com.cowave.hub.admin.domain.rbac.entity.command.DeptUpdate;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptPostDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.DeptUserDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.UserNameDto;
import com.cowave.hub.admin.domain.rbac.entity.query.DeptPostQuery;
import com.cowave.hub.admin.domain.rbac.entity.query.DeptQuery;
import com.cowave.hub.admin.domain.rbac.entity.query.DeptUserQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.DeptExportVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.DeptTreeVo;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface DeptService {

    /**
     * 列表
     */
    List<DeptDto> list(DeptQuery query);

    /**
     * 详情
     */
    DeptDto info(Integer deptId);

    /**
     * 新增
     */
    void create(DeptCreate deptCreate);

    /**
     * 删除
     */
    void delete(List<Integer> deptIds);

    /**
     * 修改
     */
    void update(DeptUpdate deptUpdate);

    /**
     * 导出
     */
    List<DeptExportVo> export(DeptQuery query);

    /**
     * 部门组织架构
     */
    List<Tree<Integer>> queryDiagram(Integer deptId);

    /**
     * 部门岗位树
     */
    Tree<String> queryPostDiagram();

    /**
     * 部门用户树
     */
    Tree<String> queryUserDiagram();

    /**
     * 添加部门岗位
     */
    void addPosts(DeptPostAssign postAssign);

    /**
     * 移除部门岗位
     */
    void removePosts(Integer deptId, List<Integer> postIds);

    /**
     * 已配置岗位
     */
    Page<DeptPostDto> queryConfiguredPosts(DeptPostQuery query, long pageIndex, long pageSize);

    /**
     * 未配置岗位
     */
    Page<DeptPostDto> queryUnConfiguredPosts(DeptPostQuery query, long pageIndex, long pageSize);

    /**
     * 添加部门成员
     */
    void addMembers(DeptMemberAssign memberAssign);

    /**
     * 修改部门负责人
     */
    void updateMember(DeptMemberUpdate memberUpdate);

    /**
     * 移除部门成员
     */
    void removeMembers(Integer deptId, List<Integer> userIds);

    /**
     * 已加入成员
     */
    Page<DeptUserDto> queryJoinedMembers(DeptUserQuery query, long pageIndex, long pageSize);

    /**
     * 未加入成员
     */
    Page<DeptUserDto> queryUnJoinedMembers(DeptUserQuery query, long pageIndex, long pageSize);

    /**
     * 部门流程候选人
     */
    List<UserNameDto> queryCandidatesByCode(String deptCode);

    /**
     * 部门名称
     */
    List<String> queryNamesById(List<Integer> deptIds);

    /**
     * 部门选项
     */
    List<DeptTreeVo> deptOptions();

}
