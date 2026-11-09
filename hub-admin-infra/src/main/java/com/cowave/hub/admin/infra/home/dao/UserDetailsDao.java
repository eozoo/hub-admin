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
package com.cowave.hub.admin.infra.home.dao;

import com.cowave.hub.admin.domain.auth.enums.AuthType;
import com.cowave.hub.admin.domain.home.repository.UserDetailsRepository;
import com.cowave.hub.admin.domain.home.entity.HubMember;
import com.cowave.hub.admin.domain.rbac.entity.dto.TenantAccessDto;
import com.cowave.hub.admin.domain.rbac.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.entity.dto.PermitScopeDto;
import com.cowave.hub.admin.infra.home.mapper.HubMemberRoleMapper;
import com.cowave.hub.admin.infra.rbac.mapper.TenantUserMapper;
import com.cowave.hub.admin.infra.rbac.mapper.MenuMapper;
import com.cowave.hub.admin.infra.rbac.mapper.RoleMapper;
import com.cowave.zoo.framework.access.security.AccessUserDetails;
import com.cowave.zoo.framework.configuration.ApplicationProperties;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.cowave.zoo.framework.access.security.Permission.PERMIT_ADMIN;
import static com.cowave.zoo.framework.access.security.Permission.ROLE_ADMIN;

/**
 * @author shanhuiming
 */
@RequiredArgsConstructor
@Repository
public class UserDetailsDao implements UserDetailsRepository {
    private final ApplicationProperties applicationProperties;
    private final TenantUserMapper tenantUserMapper;
    private final MenuMapper sysMenuMapper;
    private final RoleMapper sysRoleMapper;
    private final HubMemberRoleMapper hubMemberRoleMapper;

    @Override
    public AccessUserDetails queryUserDetails(SysTenant sysTenant, SysUser sysUser, boolean accessStore) {
        // 应用授权沿用签发时的租户，重新检查成员有效性并读取当前组织与权限。
        TenantAccessDto tenantAccess = tenantUserMapper.selectTenantAccess(sysUser.getUserId(), sysTenant.getTenantId());
        if (tenantAccess == null) {
            return null;
        }
        AccessUserDetails userDetails = AccessUserDetails.newUserDetails();
        userDetails.setAccessStore(accessStore);
        userDetails.setAuthType(AuthType.SYS.getVal());
        // 用户信息
        userDetails.setUserType(String.valueOf(sysUser.getUserType().getVal()));
        userDetails.setTenantId(tenantAccess.getTenantId());
        userDetails.setTenantCode(tenantAccess.getTenantCode());
        userDetails.setUserId(sysUser.getUserId());
        userDetails.setUserCode(tenantAccess.getUserCode());
        userDetails.setUsername(sysUser.getUserAccount());
        userDetails.setUserNick(sysUser.getUserName());
        // 部门信息
        userDetails.setDeptId(tenantAccess.getDeptId());
        userDetails.setDeptCode(tenantAccess.getDeptCode());
        userDetails.setDeptName(tenantAccess.getDeptName());
        // 角色信息
        List<String> roleCodes = sysRoleMapper.selectRoleCodes(tenantAccess.getTenantId(), sysUser.getUserId());
        userDetails.setRoles(roleCodes);
        // 权限信息
        if(roleCodes.contains(ROLE_ADMIN)){
            userDetails.setPermissions(List.of(PERMIT_ADMIN));
        }else{
            // 操作权限 + 数据权限
            List<PermitScopeDto> permitScopes =
                    sysMenuMapper.selectPermitScopes(tenantAccess.getTenantId(), sysUser.getUserId());
            userDetails.setPermissions(getPermits(permitScopes));
            userDetails.setPermitScopes(getPermitScopes(permitScopes));
        }
        // 集群信息
        userDetails.setClusterId(applicationProperties.getClusterId());
        userDetails.setClusterLevel(applicationProperties.getClusterLevel());
        userDetails.setClusterName(applicationProperties.getClusterName());
        return userDetails;
    }

    @Override
    public AccessUserDetails queryMemberDetails(SysTenant sysTenant, HubMember hubMember) {
        AccessUserDetails userDetails = AccessUserDetails.newUserDetails();
        userDetails.setAuthType(AuthType.MEMBER.getVal());
        // 用户信息
        userDetails.setUserType(hubMember.getMemberType().getVal());
        userDetails.setTenantId(sysTenant.getTenantId());
        userDetails.setTenantCode(sysTenant.getTenantCode());
        userDetails.setUserId(hubMember.getMemberId());
        userDetails.setUserCode(hubMember.getMemberCode());
        userDetails.setUsername(hubMember.getMemberAccount());
        userDetails.setUserNick(hubMember.getMemberName());
        // 角色信息
        List<String> roleCodes = hubMemberRoleMapper.getRoleCodesByMemberId(sysTenant.getTenantId(), hubMember.getMemberId());
        userDetails.setRoles(roleCodes);
        // 操作权限 + 数据权限
        if (roleCodes.contains(ROLE_ADMIN)) {
            userDetails.setPermissions(List.of(PERMIT_ADMIN));
        } else {
            List<PermitScopeDto> permitScopes =
                    hubMemberRoleMapper.queryPermitScopes(sysTenant.getTenantId(), hubMember.getMemberId());
            userDetails.setPermissions(getPermits(permitScopes));
            userDetails.setPermitScopes(getPermitScopes(permitScopes));
        }
        // 集群信息
        userDetails.setClusterId(applicationProperties.getClusterId());
        userDetails.setClusterLevel(applicationProperties.getClusterLevel());
        userDetails.setClusterName(applicationProperties.getClusterName());
        return userDetails;
    }

    private List<String> getPermits(List<PermitScopeDto> list) {
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        Set<String> permits = new HashSet<>();
        for (PermitScopeDto dto : list) {
                permits.add(dto.getPermit());
        }
        return permits.stream().toList();
    }

    private Map<String, List<Integer>> getPermitScopes(List<PermitScopeDto> list) {
        if (CollectionUtils.isEmpty(list)) {
            return new HashMap<>();
        }

        Map<String, List<Integer>> map = new HashMap<>();
        for (PermitScopeDto permitScope : list) {
            if (permitScope.getScopeId() == null) {
                continue;
            }
            map.computeIfAbsent(permitScope.getPermit(), k -> new ArrayList<>()).add(permitScope.getScopeId());
        }
        return map;
    }
}
