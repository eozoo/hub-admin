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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.rbac.entity.SysScope;
import com.cowave.hub.admin.domain.rbac.entity.query.ScopeQuery;
import com.cowave.hub.admin.domain.rbac.repository.ScopeRepository;
import com.cowave.hub.admin.infra.rbac.mapper.ScopeMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;
import lombok.RequiredArgsConstructor;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cowave.hub.admin.domain.rbac.entity.SysScopeMenu;
import com.cowave.hub.admin.infra.rbac.mapper.ScopeMenuMapper;
import com.cowave.zoo.tools.Collections;

import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class ScopeDao extends ServiceImpl<ScopeMapper, SysScope> implements ScopeRepository {
    private final ScopeMenuMapper scopeMenuMapper;

    @Override
    public Page<SysScope> queryList(Integer tenantId, ScopeQuery query, long pageIndex, long pageSize) {
        return lambdaQuery().eq(SysScope::getTenantId, tenantId)
                .like(StringUtils.isNotBlank(query.getKeyword()), SysScope::getScopeName, query.getKeyword())
                .orderByAsc(SysScope::getScopeId).page(new Page<>(pageIndex, pageSize));
    }

    @Override
    public SysScope queryById(Integer tenantId, Integer scopeId) {
        return lambdaQuery().eq(SysScope::getTenantId, tenantId).eq(SysScope::getScopeId, scopeId).one();
    }

    @Override
    public List<SysScope> queryByIds(Integer tenantId, List<Integer> ids) {
        return ids.isEmpty() ? List.of() : lambdaQuery().eq(SysScope::getTenantId, tenantId)
                .in(SysScope::getScopeId, ids).list();
    }

    @Override
    public List<SysScope> queryOptions(Integer tenantId) {
        return lambdaQuery().select(SysScope::getScopeId, SysScope::getScopeName)
                .eq(SysScope::getTenantId, tenantId).orderByAsc(SysScope::getScopeId).list();
    }

    @Override
    public List<Integer> queryMenuIds(Integer tenantId, Integer scopeId) {
        List<SysScopeMenu> menus = scopeMenuMapper.selectList(new LambdaQueryWrapper<SysScopeMenu>()
                .eq(SysScopeMenu::getTenantId, tenantId).eq(SysScopeMenu::getScopeId, scopeId)
                .orderByAsc(SysScopeMenu::getMenuId));
        return Collections.copyToList(menus, SysScopeMenu::getMenuId);
    }

    @Override
    public List<SysScopeMenu> queryMatchedMenus(Integer tenantId) {
        return baseMapper.queryMatchedMenus(tenantId);
    }

    @Override
    public boolean referencesConflict(Integer tenantId) {
        return baseMapper.referencesConflict(tenantId);
    }

    @Override
    public void delete(Integer tenantId, List<Integer> scopeIds) {
        if (!scopeIds.isEmpty()) {
            lambdaUpdate().eq(SysScope::getTenantId, tenantId).in(SysScope::getScopeId, scopeIds).remove();
        }
    }

    @Override
    public void updateName(SysScope scope) {
        lambdaUpdate().eq(SysScope::getTenantId, scope.getTenantId()).eq(SysScope::getScopeId, scope.getScopeId())
                .set(SysScope::getScopeName, scope.getScopeName()).set(SysScope::getRemark, scope.getRemark())
                .set(SysScope::getUpdateBy, scope.getUpdateBy()).set(SysScope::getUpdateTime, scope.getUpdateTime()).update();
    }

    @Override
    public void updateContent(SysScope scope) {
        lambdaUpdate().eq(SysScope::getTenantId, scope.getTenantId()).eq(SysScope::getScopeId, scope.getScopeId())
                .set(SysScope::getScopeContent, scope.getScopeContent(),
                        "typeHandler=com.cowave.zoo.framework.support.mybatis.handler.JsonObjectHandler")
                .set(SysScope::getUpdateBy, scope.getUpdateBy()).set(SysScope::getUpdateTime, scope.getUpdateTime()).update();
    }

    @Override
    public void deleteMenus(Integer tenantId, List<Integer> scopeIds) {
        if (!scopeIds.isEmpty()) {
            scopeMenuMapper.delete(new LambdaQueryWrapper<SysScopeMenu>()
                    .eq(SysScopeMenu::getTenantId, tenantId).in(SysScopeMenu::getScopeId, scopeIds));
        }
    }

    @Override
    public void saveMenus(List<SysScopeMenu> menus) {
        for (SysScopeMenu menu : menus) {
            scopeMenuMapper.insert(menu);
        }
    }
    @Override
    public void deleteMenusByMenuIds(Integer tenantId, List<Integer> menuIds) {
        if (!menuIds.isEmpty()) {
            scopeMenuMapper.delete(new LambdaQueryWrapper<SysScopeMenu>()
                    .eq(SysScopeMenu::getTenantId, tenantId).in(SysScopeMenu::getMenuId, menuIds));
        }
    }
}
