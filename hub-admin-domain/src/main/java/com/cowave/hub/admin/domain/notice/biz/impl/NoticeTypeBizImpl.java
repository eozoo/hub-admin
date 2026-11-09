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
package com.cowave.hub.admin.domain.notice.biz.impl;

import com.cowave.hub.admin.domain.notice.biz.NoticeTypeBiz;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import com.cowave.hub.admin.domain.notice.repository.NoticeTypeRepository;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Objects;
import com.cowave.zoo.framework.access.operation.OperationContext;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class NoticeTypeBizImpl implements NoticeTypeBiz {
    private final NoticeTypeRepository typeRepository;

    @Override
    public void create(SysNoticeType type) {
        HttpAsserts.isFalse(typeRepository.codeConflict(type.getTenantId(), type.getTypeCode(), null),
                BAD_REQUEST, "{admin.notice.type.code.conflict}");
        typeRepository.save(type);
    }

    @Override
    public void update(SysNoticeType type) {
        SysNoticeType preType = typeRepository.queryById(type.getTenantId(), type.getTypeId());
        if (preType == null || preType.getIsDeleted() == 1) {
            return;
        }
        if (!Objects.equals(preType.getTypeCode(), type.getTypeCode())) {
            // 内置类型编码固定，普通类型改码时检查占用。
            HttpAsserts.isFalse(preType.isBuiltin(), BAD_REQUEST, "{admin.notice.type.builtin}");
            HttpAsserts.isFalse(typeRepository.codeConflict(type.getTenantId(), type.getTypeCode(), type.getTypeId()),
                    BAD_REQUEST, "{admin.notice.type.code.conflict}");
        }
        OperationContext.prepareContent(preType);
        typeRepository.updateType(type);
    }

    @Override
    public void delete(Integer tenantId, Long id) {
        SysNoticeType preType = typeRepository.queryById(tenantId, id);
        if (preType == null || preType.getIsDeleted() == 1) {
            return;
        }
        HttpAsserts.isFalse(preType.isBuiltin(), BAD_REQUEST, "{admin.notice.type.builtin}");
        OperationContext.prepareContent(preType);
        typeRepository.deleteType(tenantId, id);
    }

}
