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
package com.cowave.hub.admin.service.auth.impl;

import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.lang.tree.TreeNodeConfig;
import com.cowave.hub.admin.domain.auth.biz.UserTokenBiz;
import com.cowave.hub.admin.domain.auth.entity.SysUserToken;
import com.cowave.hub.admin.domain.auth.entity.SysUserTokenMenu;
import com.cowave.hub.admin.domain.auth.entity.command.ApiTokenCreate;
import com.cowave.hub.admin.domain.auth.entity.vo.ApiTokenVo;
import com.cowave.hub.admin.domain.auth.repository.facade.UserTokenRepositoryFacade;
import com.cowave.hub.admin.domain.rbac.entity.dto.ApiPermitMenu;
import com.cowave.hub.admin.domain.rbac.entity.dto.PermitScopeDto;
import com.cowave.hub.admin.domain.rbac.repository.facade.MenuRepositoryFacade;
import com.cowave.hub.admin.service.auth.ApiTokenService;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.framework.access.security.AccessUserDetails;
import com.cowave.zoo.framework.access.security.BearerTokenDelegate;
import com.cowave.zoo.framework.configuration.ApplicationProperties;
import com.cowave.zoo.framework.helper.redis.RedisHelper;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.http.client.asserts.HttpHintException;
import com.cowave.zoo.tools.NetUtils;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.SecureDigestAlgorithm;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Key;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.cowave.hub.admin.domain.AdminRedisKeys.AUTH_API;
import static com.cowave.hub.admin.domain.AdminRedisKeys.AUTH_API_CURRENT;
import static com.cowave.hub.admin.domain.auth.enums.AuthType.API;
import static com.cowave.zoo.framework.access.security.BearerTokenDelegate.*;
import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;
import static com.cowave.zoo.http.client.constants.HttpCode.FORBIDDEN;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class ApiTokenServiceImpl implements ApiTokenService {
    private final ApplicationProperties applicationProperties;
    private final BearerTokenDelegate bearerTokenDelegate;
    private final RedisHelper redisHelper;
    private final UserTokenBiz tokenBiz;
    private final MenuRepositoryFacade menuRepositoryFacade;
    private final UserTokenRepositoryFacade userTokenRepositoryFacade;

    @Override
    public List<Tree<Integer>> getApiTree() {
        List<ApiPermitMenu> menus = queryApiPermits();
        return TreeUtil.build(menus, 0, new TreeNodeConfig()
                .setIdKey("id").setParentIdKey("pid").setNameKey("label").setChildrenKey("children"), (menu, node) -> {
            node.setId(menu.getMenuId());
            node.setParentId(menu.getParentId());
            node.setName(menu.getMenuName());
            node.put("menuType", menu.getMenuType());
            node.put("menuPermit", menu.getMenuPermit());
            node.put("scopeId", menu.getScopeId());
            node.put("scopes", menu.getScopes());
        });
    }

    @Override
    public List<ApiTokenVo> listApiToken() {
        Integer tenantId = Access.userDetails().getTenantId();
        // 令牌信息
        List<SysUserToken> tokens = userTokenRepositoryFacade.queryByUser(tenantId, Access.userId());
        if (tokens.isEmpty()) {
            return List.of();
        }
        // 令牌权限
        List<Integer> tokenIds = Collections.copyToList(tokens, SysUserToken::getTokenId);
        Map<Integer, List<SysUserTokenMenu>> tokenMenus = Collections.groupToMap(
                userTokenRepositoryFacade.queryMenus(tenantId, tokenIds), SysUserTokenMenu::getTokenId);
        // MGET保持请求顺序，缺失记录为null
        List<String> accessKeys = Collections.copyToList(tokens,
                token -> AUTH_API_CURRENT.formatted(token.getTokenId()));
        List<Map<String, Object>> accessInfos = redisHelper.getMultiValue(accessKeys);
        // 填充信息
        List<ApiTokenVo> tokenVoList = new ArrayList<>();
        for (int i = 0; i < tokens.size(); i++) {
            SysUserToken token = tokens.get(i);
            ApiTokenVo tokenVo = ApiTokenVo.fromToken(token);
            // 权限
            List<String> tokenPermits = tokenMenus.getOrDefault(token.getTokenId(), List.of())
                    .stream().map(SysUserTokenMenu::getPermit).distinct().toList();
            tokenVo.setPermits(tokenPermits);
            // 访问信息
            Map<String, Object> accessInfo = accessInfos.get(i);
            if (accessInfo != null) {
                tokenVo.setAccessIp((String) accessInfo.get("ip"));
                tokenVo.setAccessUrl((String) accessInfo.get("url"));
                tokenVo.setAccessTime((Date) accessInfo.get("time"));
            }
            tokenVoList.add(tokenVo);
        }
        return tokenVoList;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public String createApiToken(ApiTokenCreate tokenCreate) {
        SysUserToken userToken = tokenCreate.newToken();
        userToken.setCreateTime(Access.accessTime());
        HttpAsserts.isTrue(userToken.getExpireTime() == null || userToken.getExpireTime().after(userToken.getCreateTime()),
                BAD_REQUEST, "{admin.auth.api.expiry.invalid}");
        // IP限制
        List<NetUtils.IpMask> rules = new ArrayList<>();
        if (StringUtils.isNotBlank(userToken.getIpRule())) {
            try {
                for (String ip : userToken.getIpRule().split(",", -1)) {
                    rules.add(new NetUtils.IpMask(ip.trim()));
                }
            } catch (IllegalArgumentException exception) {
                throw new HttpHintException(BAD_REQUEST, "{admin.auth.api.ip.invalid}");
            }
        }
        // 申请的令牌权限
        List<PermitScopeDto> applyPermits = tokenCreate.getMenuScopes() == null ? List.of() : tokenCreate.getMenuScopes();
        Map<String, Integer> selected = new LinkedHashMap<>();
        for (PermitScopeDto apply : applyPermits) {
            HttpAsserts.notNull(apply, BAD_REQUEST, "{admin.auth.api.permission.invalid}");
            if (StringUtils.isBlank(apply.getPermit())) {
                continue;
            }
            HttpAsserts.isFalse(selected.containsKey(apply.getPermit()),
                    BAD_REQUEST, "{admin.auth.api.permission.duplicate}");
            selected.put(apply.getPermit(), apply.getScopeId());
        }
        // 用户拥有的权限
        List<ApiPermitMenu> permitMenus = queryApiPermits();
        Map<String, ApiPermitMenu> allowed = permitMenus.stream().filter(
                menu -> "B".equals(menu.getMenuType()) && StringUtils.isNotBlank(menu.getMenuPermit()))
                .collect(Collectors.toMap(ApiPermitMenu::getMenuPermit, menu -> menu, (first, next) -> first));
        // 选择的权限
        for (Map.Entry<String, Integer> entry : selected.entrySet()) {
            // 权限不足
            ApiPermitMenu menu = allowed.get(entry.getKey());
            HttpAsserts.notNull(menu, FORBIDDEN, "{admin.auth.api.permission.invalid}");
            if (entry.getValue() != null) {
                boolean scopeAllowed = menu.getScopes().stream().anyMatch(
                        scope -> Objects.equals(scope.getScopeId(), entry.getValue()));
                HttpAsserts.isTrue(scopeAllowed, FORBIDDEN, "{admin.auth.api.scope.invalid}");
            }
            if (entry.getValue() == null && !Access.isAdminUser()) {
                entry.setValue(menu.getScopeId());
            }
        }
        // 保存令牌信息
        AccessUserDetails userDetails = Access.userDetails();
        userToken.setTenantId(userDetails.getTenantId());
        userToken.setUserId(userDetails.getUserId());
        userToken.setTokenValue("");
        List<SysUserTokenMenu> menus = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : selected.entrySet()) {
            SysUserTokenMenu menu = new SysUserTokenMenu();
            menu.setTenantId(userToken.getTenantId());
            menu.setPermit(entry.getKey());
            menu.setScopeId(entry.getValue());
            menus.add(menu);
        }
        tokenBiz.create(userToken, menus);
        // 令牌信息
        Map<String, List<Integer>> scopePermits = new HashMap<>();
        selected.forEach((permit, scopeId) -> {
            if (scopeId != null) {
                scopePermits.put(permit, List.of(scopeId));
            }
        });
        JwtBuilder builder = Jwts.builder()
                .claim(CLAIM_ACCESS_ID, String.valueOf(userToken.getTokenId()))
                .claim(CLAIM_TYPE, API.getVal())
                .claim(CLAIM_TENANT_ID, userDetails.getTenantId())
                .claim(CLAIM_TENANT_CODE, userDetails.getTenantCode())
                .claim(CLAIM_USER_ID, userDetails.getUserId())
                .claim(CLAIM_USER_CODE, userDetails.getUserCode())
                .claim(CLAIM_USER_TYPE, userDetails.getUserType())
                .claim(CLAIM_USER_PROPERTIES, userDetails.getUserProperties())
                .claim(CLAIM_USER_NAME, userDetails.getUserNick())
                .claim(CLAIM_USER_ACCOUNT, userDetails.getUsername())
                .claim(CLAIM_DEPT_ID, userDetails.getDeptId())
                .claim(CLAIM_DEPT_CODE, userDetails.getDeptCode())
                .claim(CLAIM_DEPT_NAME, userDetails.getDeptName())
                .claim(CLAIM_CLUSTER_ID, applicationProperties.getClusterId())
                .claim(CLAIM_CLUSTER_LEVEL, applicationProperties.getClusterLevel())
                .claim(CLAIM_CLUSTER_NAME, applicationProperties.getClusterName())
                .claim(CLAIM_USER_ROLE, List.of())
                .claim(CLAIM_USER_PERM, new ArrayList<>(selected.keySet()))
                .claim(CLAIM_USER_SCOPE, scopePermits)
                .claim(CLAIM_DEVICE_LIMIT, 0)
                .claim(CLAIM_ACCESS_STORE, 0)
                .issuer(bearerTokenDelegate.getAccessIssuer())
                .issuedAt(Access.accessTime());
        if (userToken.getExpireTime() != null) {
            builder.expiration(userToken.getExpireTime());
        }
        // 签发令牌
        SignatureAlgorithm algorithm = bearerTokenDelegate.getAccessAlgorithm();
        Key signingKey = bearerTokenDelegate.getAccessSigningKey(bearerTokenDelegate.getAccessAlgorithm());
        SecureDigestAlgorithm<Key, Key> digest =
                (SecureDigestAlgorithm<Key, Key>) Jwts.SIG.get().forKey(algorithm.getValue());
        String tokenValue = builder.signWith(signingKey, digest).compact();
        userToken.setTokenValue(tokenValue);
        // 更新令牌值
        tokenBiz.updateValue(userToken);
        // 生效令牌访问限制
        if (userToken.getExpireTime() == null) {
            redisHelper.putValue(AUTH_API.formatted(userToken.getTokenId()), rules);
        } else {
            long duration = userToken.getExpireTime().getTime() - System.currentTimeMillis();
            HttpAsserts.isTrue(duration > 0, BAD_REQUEST, "{admin.auth.api.expiry.invalid}");
            redisHelper.putExpire(AUTH_API.formatted(userToken.getTokenId()), rules, duration, TimeUnit.MILLISECONDS);
        }
        return tokenValue;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteApiToken(Integer tokenId) {
        Integer tenantId = Access.userDetails().getTenantId();
        SysUserToken ownedToken = userTokenRepositoryFacade.queryOwned(tenantId, Access.userId(), tokenId);
        if (ownedToken == null) {
            return;
        }
        tokenBiz.delete(tenantId, Access.userId(), tokenId);
        redisHelper.delete(AUTH_API.formatted(tokenId));
        redisHelper.delete(AUTH_API_CURRENT.formatted(tokenId));
    }

    private List<ApiPermitMenu> queryApiPermits() {
        boolean admin = Access.isAdminUser();
        List<ApiPermitMenu> menus = menuRepositoryFacade.queryApiPermits(Access.tenantId(), Access.userId(), admin);
        if (!admin) {
            for (ApiPermitMenu menu : menus) {
                if (!menu.getScopes().isEmpty()) {
                    menu.setScopeId(menu.getScopes().get(0).getScopeId());
                }
            }
        }
        return menus;
    }
}
