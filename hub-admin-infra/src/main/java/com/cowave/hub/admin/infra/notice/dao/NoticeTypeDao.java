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
package com.cowave.hub.admin.infra.notice.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import com.cowave.hub.admin.domain.notice.repository.NoticeTypeRepository;
import com.cowave.hub.admin.infra.notice.mapper.NoticeTypeMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

/**
 * @author shanhuiming
 */
@Repository
public class NoticeTypeDao extends ServiceImpl<NoticeTypeMapper, SysNoticeType> implements NoticeTypeRepository {

    @Override
    public Page<SysNoticeType> queryList(Integer tenantId, String keyword, long pageIndex, long pageSize) {
        return lambdaQuery().eq(SysNoticeType::getTenantId, tenantId)
                .eq(SysNoticeType::getIsDeleted, 0)
                .and(StringUtils.isNotBlank(keyword), q -> q.like(SysNoticeType::getTypeName, keyword)
                        .or().like(SysNoticeType::getTypeCode, keyword))
                .orderByAsc(SysNoticeType::getTypeId)
                .page(new Page<>(pageIndex, pageSize));
    }

    @Override
    public SysNoticeType queryById(Integer tenantId, Long id) {
        return lambdaQuery().eq(SysNoticeType::getTenantId, tenantId)
                .eq(SysNoticeType::getTypeId, id).one();
    }

    @Override
    public boolean codeConflict(Integer tenantId, String typeCode, Long excludeId) {
        return lambdaQuery().eq(SysNoticeType::getTenantId, tenantId)
                .eq(SysNoticeType::getTypeCode, typeCode)
                .eq(SysNoticeType::getIsDeleted, 0)
                .ne(excludeId != null, SysNoticeType::getTypeId, excludeId).exists();
    }

    @Override
    public void updateType(SysNoticeType type) {
        lambdaUpdate().eq(SysNoticeType::getTenantId, type.getTenantId())
                .eq(SysNoticeType::getTypeId, type.getTypeId())
                .eq(SysNoticeType::getIsDeleted, 0)
                .set(SysNoticeType::getTypeName, type.getTypeName())
                .set(SysNoticeType::getTypeCode, type.getTypeCode())
                .set(SysNoticeType::getStatus, type.getStatus())
                .set(SysNoticeType::getUpdateBy, type.getUpdateBy())
                .set(SysNoticeType::getUpdateTime, type.getUpdateTime()).update();
    }

    @Override
    public void deleteType(Integer tenantId, Long id) {
        lambdaUpdate().eq(SysNoticeType::getTenantId, tenantId)
                .eq(SysNoticeType::getTypeId, id)
                .set(SysNoticeType::getIsDeleted, 1).update();
    }

    @Override
    public SysNoticeType queryByCode(Integer tenantId, String typeCode) {
        return lambdaQuery().eq(SysNoticeType::getTenantId, tenantId)
                .eq(SysNoticeType::getTypeCode, typeCode)
                .eq(SysNoticeType::getIsDeleted, 0).one();
    }

}
