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

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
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
import com.cowave.hub.admin.domain.rbac.repository.DeptRepository;
import com.cowave.hub.admin.infra.rbac.mapper.DeptMapper;
import com.cowave.hub.admin.infra.rbac.mapper.DeptDiagramMapper;
import com.cowave.hub.admin.infra.rbac.mapper.DeptPostMapper;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class DeptDao extends ServiceImpl<DeptMapper, SysDept> implements DeptRepository {
    private final DeptDiagramMapper deptDiagramMapper;
    private final DeptPostMapper deptPostMapper;

    @Override
    public List<DeptDto> queryList(Integer tenantId, DeptQuery query) {
        List<DeptDto> departments = baseMapper.queryList(tenantId, query);
        Map<Integer, List<Integer>> parents = new HashMap<>();
        for (SysDeptDiagram relation : queryDeptParents(tenantId)) {
            parents.computeIfAbsent(relation.getDeptId(), id -> new ArrayList<>()).add(relation.getParentId());
        }
        for (DeptDto department : departments) {
            department.setParentIds(parents.getOrDefault(department.getDeptId(), List.of()));
        }
        return departments;
    }

    @Override
    public DeptDto queryById(Integer tenantId, Integer deptId) {
        SysDept dept = lambdaQuery().eq(SysDept::getTenantId, tenantId).eq(SysDept::getDeptId, deptId).one();
        if (dept == null) {
            return null;
        }
        DeptDto result = com.cowave.zoo.tools.Converts.copyProperties(dept, DeptDto.class);
        result.setParentIds(Collections.copyToList(deptDiagramMapper.selectList(new LambdaQueryWrapper<SysDeptDiagram>()
                .eq(SysDeptDiagram::getTenantId, tenantId).eq(SysDeptDiagram::getDeptId, deptId)
                .eq(SysDeptDiagram::getRelationType, "administrative").orderByAsc(SysDeptDiagram::getParentId)),
                SysDeptDiagram::getParentId));
        return result;
    }

    @Override
    public Page<DeptPostDto> queryPosts(Integer tenantId, DeptPostQuery query, boolean configured, long pageIndex, long pageSize) {
        Page<DeptPostDto> page = new Page<>(pageIndex, pageSize);
        return page.setRecords(baseMapper.queryPosts(page, tenantId, query, configured));
    }

    @Override
    public boolean codeConflict(Integer tenantId, String deptCode, Integer excludeId) {
        return lambdaQuery().eq(SysDept::getTenantId, tenantId).eq(SysDept::getDeptCode, deptCode)
                .ne(excludeId != null, SysDept::getDeptId, excludeId).exists();
    }

    @Override
    public boolean exists(Integer tenantId, Integer deptId) {
        return lambdaQuery().eq(SysDept::getTenantId, tenantId).eq(SysDept::getDeptId, deptId).exists();
    }

    @Override
    public List<SysDept> queryByIds(Integer tenantId, List<Integer> ids) {
        return ids.isEmpty() ? List.of() : lambdaQuery().eq(SysDept::getTenantId, tenantId).in(SysDept::getDeptId, ids).list();
    }

    @Override
    public List<SysDeptPost> queryPostRelations(Integer tenantId, Integer deptId) {
        return deptPostMapper.selectList(new LambdaQueryWrapper<SysDeptPost>()
                .eq(SysDeptPost::getTenantId, tenantId).eq(SysDeptPost::getDeptId, deptId).orderByAsc(SysDeptPost::getPostId));
    }

    @Override
    public void delete(Integer tenantId, List<Integer> ids) {
        if (!ids.isEmpty()) {
            lambdaUpdate().eq(SysDept::getTenantId, tenantId).in(SysDept::getDeptId, ids).remove();
        }
    }

    @Override
    public void updateDept(SysDept dept) {
        lambdaUpdate().eq(SysDept::getTenantId, dept.getTenantId()).eq(SysDept::getDeptId, dept.getDeptId())
                .set(SysDept::getDeptName, dept.getDeptName()).set(SysDept::getDeptCode, dept.getDeptCode())
                .set(SysDept::getDeptType, dept.getDeptType())
                .set(SysDept::getDeptPhone, dept.getDeptPhone())
                .set(SysDept::getDeptAddr, dept.getDeptAddr()).set(SysDept::getRemark, dept.getRemark())
                .set(SysDept::getUpdateBy, dept.getUpdateBy()).set(SysDept::getUpdateTime, dept.getUpdateTime()).update();
    }

    @Override
    public void saveParents(List<SysDeptDiagram> relations) {
        for (SysDeptDiagram relation : relations) {
            deptDiagramMapper.insert(relation);
        }
    }

    @Override
    public void deleteParents(Integer tenantId, List<Integer> ids) {
        deptDiagramMapper.delete(new LambdaQueryWrapper<SysDeptDiagram>().eq(SysDeptDiagram::getTenantId, tenantId)
                .in(SysDeptDiagram::getDeptId, ids).eq(SysDeptDiagram::getRelationType, "administrative"));
    }

    @Override
    public void deleteRelations(Integer tenantId, List<Integer> ids) {
        deptDiagramMapper.delete(new LambdaQueryWrapper<SysDeptDiagram>().eq(SysDeptDiagram::getTenantId, tenantId)
                .and(q -> q.in(SysDeptDiagram::getDeptId, ids).or().in(SysDeptDiagram::getParentId, ids)));
    }

    @Override
    public void savePosts(Integer tenantId, Integer deptId, List<Integer> postIds) {
        deptPostMapper.savePosts(tenantId, deptId, postIds);
    }

    @Override
    public void clearDefaultPost(Integer tenantId, Integer deptId) {
        deptPostMapper.update(null, new LambdaUpdateWrapper<SysDeptPost>().eq(SysDeptPost::getTenantId, tenantId)
                .eq(SysDeptPost::getDeptId, deptId).eq(SysDeptPost::getIsDefault, 1).set(SysDeptPost::getIsDefault, 0));
    }

    @Override
    public void updateDefaultPost(Integer tenantId, Integer deptId, Integer postId) {
        deptPostMapper.update(null, new LambdaUpdateWrapper<SysDeptPost>().eq(SysDeptPost::getTenantId, tenantId)
                .eq(SysDeptPost::getDeptId, deptId).eq(SysDeptPost::getPostId, postId).set(SysDeptPost::getIsDefault, 1));
    }

    @Override
    public void removePosts(Integer tenantId, List<Integer> deptIds, List<Integer> postIds) {
        deptPostMapper.delete(new LambdaQueryWrapper<SysDeptPost>().eq(SysDeptPost::getTenantId, tenantId)
                .in(SysDeptPost::getDeptId, deptIds).in(!postIds.isEmpty(), SysDeptPost::getPostId, postIds));
    }

    @Override
    public List<UserDeptDto> queryUserDepts(Integer tenantId, Integer userId) {
        return baseMapper.selectUserDepts(tenantId, userId);
    }

    @Override
    public List<DeptNameDto> queryDeptOptions(Integer tenantId) {
        return Collections.copyToList(lambdaQuery().select(SysDept::getDeptId, SysDept::getDeptName)
                .eq(SysDept::getTenantId, tenantId)
                .orderByAsc(SysDept::getDeptId).list(), DeptNameDto::fromDept);
    }

    @Override
    public List<DeptNameDto> queryDeptOptions(Integer tenantId, List<Integer> ids) {
        return ids.isEmpty() ? List.of() : Collections.copyToList(lambdaQuery()
                .select(SysDept::getDeptId, SysDept::getDeptName)
                .eq(SysDept::getTenantId, tenantId).in(SysDept::getDeptId, ids).list(), DeptNameDto::fromDept);
    }

    @Override
    public List<SysDeptDiagram> queryDeptParents(Integer tenantId) {
        return deptDiagramMapper.selectList(new LambdaQueryWrapper<SysDeptDiagram>()
                .eq(SysDeptDiagram::getTenantId, tenantId).eq(SysDeptDiagram::getRelationType, "administrative")
                .orderByAsc(SysDeptDiagram::getParentId, SysDeptDiagram::getDeptId));
    }

    @Override
    public List<DeptPostNameDto> queryDeptPostNames(
            Integer tenantId, List<String> deptPosts) {
        return deptPosts.isEmpty() ? List.of() : baseMapper.queryDeptPostNames(tenantId, deptPosts);
    }

    @Override
    public void deletePostRelations(Integer tenantId, List<Integer> postIds) {
        deptPostMapper.delete(new LambdaQueryWrapper<SysDeptPost>()
                .eq(SysDeptPost::getTenantId, tenantId)
                .in(SysDeptPost::getPostId, postIds));
    }
    @Override
    public List<SysDeptPost> queryPostRelations(Integer tenantId) {
        return deptPostMapper.selectList(new LambdaQueryWrapper<SysDeptPost>()
                .eq(SysDeptPost::getTenantId, tenantId).orderByAsc(SysDeptPost::getDeptId, SysDeptPost::getPostId));
    }
}
