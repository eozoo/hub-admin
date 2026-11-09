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
package com.cowave.hub.admin.service.sys.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.biz.DictBiz;
import com.cowave.hub.admin.domain.sys.entity.SysDictType;
import com.cowave.hub.admin.domain.sys.entity.command.DictTypeCreate;
import com.cowave.hub.admin.domain.sys.entity.command.DictTypeUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.DictTypeStatusUpdate;
import com.cowave.hub.admin.domain.sys.entity.query.DictTypeQuery;
import com.cowave.hub.admin.domain.sys.repository.facade.DictRepositoryFacade;
import com.cowave.hub.admin.service.sys.DictTypeService;
import com.cowave.zoo.framework.access.Access;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class DictTypeServiceImpl implements DictTypeService {
    private final DictBiz dictBiz;
    private final DictRepositoryFacade dictRepositoryFacade;

    @Override
    public Page<SysDictType> list(DictTypeQuery query, long pageIndex, long pageSize) {
        return dictRepositoryFacade.queryTypeList(Access.tenantId(), query, pageIndex, pageSize);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void create(DictTypeCreate typeCreate) {
        SysDictType type = typeCreate.newType();
        type.setTenantId(Access.tenantId());
        dictBiz.createType(type);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(DictTypeUpdate typeUpdate) {
        SysDictType type = typeUpdate.newType();
        type.setTenantId(Access.tenantId());
        type.setUpdateBy(Access.userAccount());
        type.setUpdateTime(Access.accessTime());
        dictBiz.updateType(type);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateStatus(DictTypeStatusUpdate statusUpdate) {
        SysDictType type = new SysDictType();
        type.setTypeId(statusUpdate.getTypeId());
        type.setStatus(statusUpdate.getStatus());
        type.setTenantId(Access.tenantId());
        type.setUpdateBy(Access.userAccount());
        type.setUpdateTime(Access.accessTime());
        dictBiz.updateTypeStatus(type);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Integer> ids) {
        dictBiz.deleteTypes(Access.tenantId(), ids);
    }
}
