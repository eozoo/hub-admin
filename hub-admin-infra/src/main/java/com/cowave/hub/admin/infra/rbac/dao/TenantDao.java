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
/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.cowave.hub.admin.infra.rbac.dao;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.rbac.entity.SysTenant;
import com.cowave.hub.admin.domain.rbac.entity.SysTenantUser;
import com.cowave.hub.admin.domain.rbac.entity.dto.TenantAccessDto;
import com.cowave.hub.admin.domain.rbac.entity.query.TenantQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.TenantManagerVo;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac.enums.TenantType;
import com.cowave.hub.admin.domain.rbac.repository.TenantRepository;
import com.cowave.hub.admin.infra.rbac.mapper.TenantMapper;
import com.cowave.hub.admin.infra.rbac.mapper.TenantUserMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
@RequiredArgsConstructor
@Repository
public class TenantDao extends ServiceImpl<TenantMapper, SysTenant> implements TenantRepository {
    private final TenantUserMapper tenantUserMapper;

    @Override
    public Page<SysTenant> queryList(TenantQuery query, long pageIndex, long pageSize) {
        return lambdaQuery()
                .and(StringUtils.isNotBlank(query.getKeyword()), wrapper -> wrapper
                        .like(SysTenant::getTenantCode, query.getKeyword())
                        .or().like(SysTenant::getTenantName, query.getKeyword()))
                .eq(query.getTenantType() != null, SysTenant::getTenantType, query.getTenantType())
                .eq(query.getStatus() != null, SysTenant::getStatus, query.getStatus())
                .orderByDesc(SysTenant::getTenantId)
                .page(new Page<>(pageIndex, pageSize));
    }

    @Override
    public SysTenant queryById(Integer tenantId) {
        return getById(tenantId);
    }

    @Override
    public List<SysTenant> queryTenantOptions() {
        return lambdaQuery()
                .eq(SysTenant::getStatus, EnableStatus.ENABLE)
                .orderByAsc(SysTenant::getTenantId)
                .list();
    }

    @Override
    public Page<TenantManagerVo> queryListManager(Integer tenantId, long pageIndex, long pageSize) {
        return baseMapper.queryListManager(new Page<>(pageIndex, pageSize), tenantId);
    }

    @Override
    public SysTenantUser queryMember(Integer tenantId, Integer userId) {
        return tenantUserMapper.selectOne(new LambdaQueryWrapper<SysTenantUser>()
                .eq(SysTenantUser::getTenantId, tenantId)
                .eq(SysTenantUser::getUserId, userId));
    }

    @Override
    public boolean conflictByCode(String tenantCode) {
        return baseMapper.existsByCode(tenantCode) > 0;
    }

    @Override
    public void initializeTenant(SysTenant tenant, String managerRoleName) {
        baseMapper.initializeTenant(tenant.getTenantId(), tenant.getCreateBy(), tenant.getCreateTime(), managerRoleName);
    }

    @Override
    public boolean updateTenant(SysTenant tenant) {
        return lambdaUpdate()
                .eq(SysTenant::getTenantId, tenant.getTenantId())
                .le(tenant.getUserLimit() > 0, SysTenant::getUserCount, tenant.getUserLimit())
                .set(SysTenant::getTenantName, tenant.getTenantName())
                .set(SysTenant::getTenantLogo, tenant.getTenantLogo())
                .set(SysTenant::getTenantDomain, tenant.getTenantDomain())
                .set(SysTenant::getUserLimit, tenant.getUserLimit())
                .set(SysTenant::getExpireTime, tenant.getExpireTime())
                .set(SysTenant::getTitle, tenant.getTitle())
                .set(SysTenant::getTenantUser, tenant.getTenantUser())
                .set(SysTenant::getTenantAddr, tenant.getTenantAddr())
                .set(SysTenant::getTenantPhone, tenant.getTenantPhone())
                .set(SysTenant::getTenantEmail, tenant.getTenantEmail())
                .set(SysTenant::getRemark, tenant.getRemark())
                .set(SysTenant::getUpdateBy, tenant.getUpdateBy())
                .set(SysTenant::getUpdateTime, tenant.getUpdateTime())
                .update();
    }

    @Override
    public void updateTenantStatus(SysTenant tenant, EnableStatus status) {
        lambdaUpdate()
                .eq(SysTenant::getTenantId, tenant.getTenantId())
                .set(SysTenant::getStatus, status)
                .set(SysTenant::getUpdateBy, tenant.getUpdateBy())
                .set(SysTenant::getUpdateTime, tenant.getUpdateTime())
                .update();
    }

    @Override
    public int joinMember(SysTenantUser member) {
        return tenantUserMapper.joinMember(member.getTenantId(),
                member.getUserId(), member.getUserCode(), member.getCreateBy(), member.getJoinTime());
    }

    @Override
    public int incrementUserCount(Integer tenantId) {
        return baseMapper.incrementUserCount(tenantId);
    }

    @Override
    public SysTenant queryPublicTenant() {
        return lambdaQuery()
                .eq(SysTenant::getTenantType, TenantType.PUBLIC)
                .eq(SysTenant::getStatus, EnableStatus.ENABLE)
                .eq(SysTenant::getIsDelete, 0)
                .one();
    }

    @Override
    public TenantAccessDto queryLoginTenant(Integer userId) {
        return tenantUserMapper.selectLoginTenant(userId);
    }

    @Override
    public TenantAccessDto queryTenantAccess(Integer userId, Integer tenantId) {
        return tenantUserMapper.selectTenantAccess(userId, tenantId);
    }

    @Override
    public List<SysTenantUser> queryUserMemberships(List<Integer> userIds) {
        return userIds.isEmpty() ? List.of() : tenantUserMapper.selectList(new LambdaQueryWrapper<SysTenantUser>()
                .in(SysTenantUser::getUserId, userIds).orderByAsc(SysTenantUser::getTenantId, SysTenantUser::getUserId));
    }

    @Override
    public boolean memberCodeConflict(Integer tenantId, String userCode, Integer excludeUserId) {
        return tenantUserMapper.exists(new LambdaQueryWrapper<SysTenantUser>().eq(SysTenantUser::getTenantId, tenantId)
                .eq(SysTenantUser::getUserCode, userCode).ne(SysTenantUser::getUserId, excludeUserId));
    }

    @Override
    public void createMember(SysTenantUser member) {
        tenantUserMapper.insert(member);
    }

    @Override
    public int leaveMembers(Integer tenantId, List<Integer> userIds, String operator, Date operationTime) {
        return tenantUserMapper.update(null, new LambdaUpdateWrapper<SysTenantUser>().eq(SysTenantUser::getTenantId, tenantId)
                .in(SysTenantUser::getUserId, userIds).isNull(SysTenantUser::getLeaveTime)
                .set(SysTenantUser::getLeaveTime, operationTime).set(SysTenantUser::getStatus, EnableStatus.DISABLE)
                .set(SysTenantUser::getIsDefault, 0).set(SysTenantUser::getUpdateBy, operator).set(SysTenantUser::getUpdateTime, operationTime));
    }

    @Override
    public void decrementUserCount(Integer tenantId, int amount) {
        lambdaUpdate().eq(SysTenant::getTenantId, tenantId)
                .setSql("user_count = GREATEST(user_count - {0}, 0)", amount).update();
    }

    @Override
    public void updateMember(SysTenantUser member) {
        tenantUserMapper.update(null, new LambdaUpdateWrapper<SysTenantUser>().eq(SysTenantUser::getTenantId, member.getTenantId())
                .eq(SysTenantUser::getUserId, member.getUserId()).isNull(SysTenantUser::getLeaveTime)
                .set(SysTenantUser::getUserRank, member.getUserRank())
                .set(SysTenantUser::getRemark, member.getRemark()).set(SysTenantUser::getUpdateBy, member.getUpdateBy())
                .set(SysTenantUser::getUpdateTime, member.getUpdateTime()));
    }

    @Override
    public void updateMemberStatus(SysTenantUser member) {
        tenantUserMapper.update(null, new LambdaUpdateWrapper<SysTenantUser>().eq(SysTenantUser::getTenantId, member.getTenantId())
                .eq(SysTenantUser::getUserId, member.getUserId()).isNull(SysTenantUser::getLeaveTime)
                .set(SysTenantUser::getStatus, member.getStatus())
                .set(member.getStatus() == EnableStatus.DISABLE, SysTenantUser::getIsDefault, 0).set(SysTenantUser::getUpdateBy, member.getUpdateBy())
                .set(SysTenantUser::getUpdateTime, member.getUpdateTime()));
    }
}
