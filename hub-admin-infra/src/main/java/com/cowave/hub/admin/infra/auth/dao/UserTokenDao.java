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
package com.cowave.hub.admin.infra.auth.dao;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.auth.entity.SysUserToken;
import com.cowave.hub.admin.domain.auth.entity.SysUserTokenMenu;
import com.cowave.hub.admin.domain.auth.entity.dto.ScopeTokenDto;
import com.cowave.hub.admin.domain.auth.repository.UserTokenRepository;
import com.cowave.hub.admin.infra.auth.mapper.UserTokenMapper;
import com.cowave.hub.admin.infra.auth.mapper.UserTokenMenuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class UserTokenDao extends ServiceImpl<UserTokenMapper, SysUserToken> implements UserTokenRepository {
    private final UserTokenMenuMapper tokenMenuMapper;

    @Override
    public List<SysUserToken> queryByUser(Integer tenantId, Integer userId) {
        return lambdaQuery()
                .eq(SysUserToken::getTenantId, tenantId)
                .eq(SysUserToken::getUserId, userId)
                .orderByDesc(SysUserToken::getCreateTime)
                .list();
    }

    @Override
    public List<SysUserTokenMenu> queryMenus(Integer tenantId, List<Integer> tokenIds) {
        if (tokenIds.isEmpty()) {
            return List.of();
        }
        return tokenMenuMapper.selectList(new LambdaQueryWrapper<SysUserTokenMenu>()
                .eq(SysUserTokenMenu::getTenantId, tenantId)
                .in(SysUserTokenMenu::getTokenId, tokenIds));
    }

    @Override
    public SysUserToken queryOwned(Integer tenantId, Integer userId, Integer tokenId) {
        return lambdaQuery()
                .eq(SysUserToken::getTenantId, tenantId)
                .eq(SysUserToken::getUserId, userId)
                .eq(SysUserToken::getTokenId, tokenId)
                .one();
    }

    @Override
    public List<ScopeTokenDto> queryScopeReferences(Integer tenantId, Integer scopeId) {
        return baseMapper.queryScopeReferences(tenantId, scopeId);
    }

    @Override
    public List<SysUserToken> queryPermissionCheckTokens(Integer tenantId, List<Integer> userIds) {
        return lambdaQuery().eq(tenantId != null, SysUserToken::getTenantId, tenantId)
                .in(!userIds.isEmpty(), SysUserToken::getUserId, userIds)
                .eq(SysUserToken::getPermissionChanged, 0).list();
    }

    @Override
    public void createMenus(Integer tokenId, List<SysUserTokenMenu> menus) {
        if (!menus.isEmpty()) {
            tokenMenuMapper.insertBatch(tokenId, menus);
        }
    }

    @Override
    public boolean delete(Integer tenantId, Integer userId, Integer tokenId) {
        return lambdaUpdate()
                .eq(SysUserToken::getTenantId, tenantId)
                .eq(SysUserToken::getUserId, userId)
                .eq(SysUserToken::getTokenId, tokenId)
                .remove();
    }

    @Override
    public void deleteMenus(Integer tenantId, Integer tokenId) {
        tokenMenuMapper.delete(new LambdaQueryWrapper<SysUserTokenMenu>()
                .eq(SysUserTokenMenu::getTenantId, tenantId)
                .eq(SysUserTokenMenu::getTokenId, tokenId));
    }

    @Override
    public void markScopeChanged(Integer tenantId, List<Integer> scopeIds) {
        if (!scopeIds.isEmpty()) {
            baseMapper.markScopeChanged(tenantId, scopeIds);
        }
    }

    @Override
    public void markPermissionChanged(List<Integer> tokenIds) {
        if (!tokenIds.isEmpty()) {
            lambdaUpdate().in(SysUserToken::getTokenId, tokenIds)
                    .set(SysUserToken::getPermissionChanged, 1).update();
        }
    }
}
