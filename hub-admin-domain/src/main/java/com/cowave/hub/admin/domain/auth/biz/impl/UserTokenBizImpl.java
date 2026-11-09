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
package com.cowave.hub.admin.domain.auth.biz.impl;

import com.cowave.hub.admin.domain.auth.biz.UserTokenBiz;
import com.cowave.hub.admin.domain.auth.entity.SysUserToken;
import com.cowave.hub.admin.domain.auth.entity.SysUserTokenMenu;
import com.cowave.hub.admin.domain.auth.repository.UserTokenRepository;
import com.cowave.hub.admin.domain.rbac.entity.dto.TokenUserPermitDto;
import com.cowave.hub.admin.domain.rbac.repository.MenuRepository;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class UserTokenBizImpl implements UserTokenBiz {
    private final UserTokenRepository userTokenRepository;
    private final MenuRepository menuRepository;

    @Override
    public void create(SysUserToken token, List<SysUserTokenMenu> menus) {
        userTokenRepository.save(token);
        userTokenRepository.createMenus(token.getTokenId(), menus);
    }

    @Override
    public void updateValue(SysUserToken token) {
        userTokenRepository.updateById(token);
    }

    @Override
    public void delete(Integer tenantId, Integer userId, Integer tokenId) {
        boolean deleted = userTokenRepository.delete(tenantId, userId, tokenId);
        if (deleted) {
            userTokenRepository.deleteMenus(tenantId, tokenId);
        }
    }

    @Override
    public void markScopeChanged(Integer tenantId, List<Integer> scopeIds) {
        userTokenRepository.markScopeChanged(tenantId, scopeIds);
    }

    @Override
    public void markAffectedTokens(Integer tenantId, List<Integer> userIds) {
        List<SysUserToken> tokens = userTokenRepository.queryPermissionCheckTokens(tenantId, userIds);
        Map<Integer, List<SysUserToken>> tenantTokens = Collections.groupToMap(tokens, SysUserToken::getTenantId);
        List<Integer> affectedIds = new ArrayList<>();
        for (Map.Entry<Integer, List<SysUserToken>> entry : tenantTokens.entrySet()) {
            Integer tokenTenantId = entry.getKey();
            List<Integer> ownerIds = entry.getValue().stream().map(SysUserToken::getUserId).distinct().toList();
            List<Integer> tokenIds = Collections.copyToList(entry.getValue(), SysUserToken::getTokenId);

            // 按用户合并全部有效角色，撤销单个角色不等于失去该操作权限。
            Map<Integer, Map<String, Set<Integer>>> grants = new HashMap<>();
            Set<Integer> administrators = new HashSet<>();
            Map<Integer, Map<String, Set<Integer>>> availableScopes = new HashMap<>();
            for (TokenUserPermitDto grant : menuRepository.queryTokenUserPermits(tokenTenantId, ownerIds)) {
                if (grant.isAdministrator()) {
                    administrators.add(grant.getUserId());
                }
                Set<Integer> scopes = grants.computeIfAbsent(grant.getUserId(), id -> new HashMap<>())
                        .computeIfAbsent(grant.getPermit(), permit -> new HashSet<>());
                if (grant.getScopeId() != null) {
                    scopes.add(grant.getScopeId());
                    if (grant.isScopeAvailable()) {
                        availableScopes.computeIfAbsent(grant.getUserId(), id -> new HashMap<>())
                                .computeIfAbsent(grant.getPermit(), permit -> new HashSet<>()).add(grant.getScopeId());
                    }
                }
            }
            Map<Integer, List<SysUserTokenMenu>> snapshots = Collections.groupToMap(
                    userTokenRepository.queryMenus(tokenTenantId, tokenIds), SysUserTokenMenu::getTokenId);
            for (SysUserToken token : entry.getValue()) {
                Map<String, Set<Integer>> permissions = grants.getOrDefault(token.getUserId(), Map.of());
                for (SysUserTokenMenu snapshot : snapshots.getOrDefault(token.getTokenId(), List.of())) {
                    // 操作许可沿用框架的前缀、通配匹配；数据范围仍按完整许可键判断。
                    boolean permitted = permissions.keySet().stream().anyMatch(permit -> matchesPermit(permit, snapshot.getPermit()));
                    Set<Integer> scopes = permissions.getOrDefault(snapshot.getPermit(), Set.of());
                    Set<Integer> validScopes = availableScopes.getOrDefault(token.getUserId(), Map.of())
                            .getOrDefault(snapshot.getPermit(), Set.of());
                    boolean covered = administrators.contains(token.getUserId()) || scopes.isEmpty()
                            || (snapshot.getScopeId() != null && validScopes.contains(snapshot.getScopeId()));
                    if (!permitted || !covered) {
                        affectedIds.add(token.getTokenId());
                        break;
                    }
                }
            }
        }
        // 只标记现有快照失去覆盖的令牌；新增许可不会扩大或改写已签发快照。
        userTokenRepository.markPermissionChanged(affectedIds);
    }

    private boolean matchesPermit(String granted, String requested) {
        String[] source = granted.split(":");
        String[] target = requested.split(":");
        for (int index = 0; index < source.length; index++) {
            if ("*".equals(source[index])) {
                return true;
            }
            if (index >= target.length || !source[index].equals(target[index])) {
                return false;
            }
        }
        return true;
    }
}
