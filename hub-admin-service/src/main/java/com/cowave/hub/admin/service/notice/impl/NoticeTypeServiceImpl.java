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
package com.cowave.hub.admin.service.notice.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.notice.biz.NoticeTypeBiz;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeTypeCreate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeTypeUpdate;
import com.cowave.hub.admin.domain.notice.repository.facade.NoticeTypeRepositoryFacade;
import com.cowave.hub.admin.service.notice.NoticeTypeService;
import com.cowave.zoo.framework.access.Access;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class NoticeTypeServiceImpl implements NoticeTypeService {
    private final NoticeTypeRepositoryFacade typeRepositoryFacade;
    private final NoticeTypeBiz typeBiz;

    @Override
    public Page<SysNoticeType> list(String keyword, long pageIndex, long pageSize) {
        return typeRepositoryFacade.queryList(Access.tenantId(), keyword, pageIndex, pageSize);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void create(NoticeTypeCreate typeCreate) {
        SysNoticeType type = typeCreate.newType();
        type.setTenantId(Access.tenantId());
        typeBiz.create(type);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(NoticeTypeUpdate typeUpdate) {
        SysNoticeType type = typeUpdate.newType();
        type.setTenantId(Access.tenantId());
        type.setUpdateBy(Access.userAccount());
        type.setUpdateTime(Access.accessTime());
        typeBiz.update(type);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(Long id) {
        typeBiz.delete(Access.tenantId(), id);
    }

}
