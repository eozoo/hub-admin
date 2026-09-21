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
package com.cowave.hub.admin.infra.rbac2.dao;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.rbac2.entity.SysUser;
import com.cowave.hub.admin.domain.rbac2.entity.SysUserRole;
import com.cowave.hub.admin.domain.rbac2.entity.vo.TenantManagerVo;
import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac2.repository.SysUserRepository;
import com.cowave.hub.admin.infra.rbac2.mapper.SysUser2Mapper;
import com.cowave.hub.admin.infra.rbac2.mapper.SysUserRole2Mapper;
import com.cowave.hub.admin.infra.rbac2.mapper.SysUserDiagram2Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class SysUser2Dao extends ServiceImpl<SysUser2Mapper, SysUser> implements SysUserRepository {
    private final SysUserDiagram2Mapper userDiagramMapper;
    private final SysUserRole2Mapper userRoleMapper;

    @Override
    public SysUser queryById(Integer userId) {
        return getById(userId);
    }

    @Override
    public SysUser queryByAccount(String userAccount) {
        return lambdaQuery()
                .eq(SysUser::getUserAccount, userAccount)
                .one();
    }

    @Override
    public boolean accountConflict(String userAccount) {
        return baseMapper.countByAccount(userAccount) > 0;
    }

    @Override
    public List<TenantManagerVo> queryManagerCandidates(String keyword) {
        return lambdaQuery()
                .select(SysUser::getUserId, SysUser::getUserAccount, SysUser::getUserName, SysUser::getUserStatus)
                .eq(SysUser::getUserStatus, EnableStatus.ENABLE)
                .and(wrapper -> wrapper.like(SysUser::getUserAccount, keyword).or().like(SysUser::getUserName, keyword))
                .orderByAsc(SysUser::getUserAccount).last("limit 20").list()
                .stream().map(TenantManagerVo::fromUser).toList();
    }

    @Override
    public List<String> queryParentNames(Integer tenantId, Integer userId) {
        return userDiagramMapper.selectParentNames(tenantId, userId);
    }

    @Override
    public void grantRole(SysUserRole userRole) {
        userRoleMapper.grantRole(userRole);
    }

    @Override
    public void removeRoles(Integer tenantId, Integer roleId, List<Integer> userIds) {
        if (!userIds.isEmpty()) {
            userRoleMapper.removeRoles(tenantId, roleId, userIds);
        }
    }

    @Override
    public void updateProfile(SysUser user) {
        lambdaUpdate()
                .eq(SysUser::getUserId, user.getUserId())
                .set(SysUser::getUserName, user.getUserName())
                .set(SysUser::getUserSex, user.getUserSex())
                .set(SysUser::getUserPhone, user.getUserPhone())
                .set(SysUser::getUserEmail, user.getUserEmail())
                .set(SysUser::getUpdateBy, user.getUpdateBy())
                .set(SysUser::getUpdateTime, user.getUpdateTime())
                .update();
    }

    @Override
    public void updateMfa(Integer userId, String mfaKey) {
        lambdaUpdate()
                .eq(SysUser::getUserId, userId)
                .set(SysUser::getMfa, mfaKey)
                .update();
    }
}
