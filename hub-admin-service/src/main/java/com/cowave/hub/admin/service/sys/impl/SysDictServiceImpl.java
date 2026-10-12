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
import com.cowave.hub.admin.domain.sys.biz.SysDictBiz;
import com.cowave.hub.admin.domain.sys.entity.SysDict;
import com.cowave.hub.admin.domain.sys.entity.command.DictCreate;
import com.cowave.hub.admin.domain.sys.entity.command.DictUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.DictStatusUpdate;
import com.cowave.hub.admin.domain.sys.entity.query.DictQuery;
import com.cowave.hub.admin.domain.sys.entity.pto.DictPto;
import com.cowave.hub.admin.domain.sys.entity.vo.DictExportVo;
import com.cowave.hub.admin.domain.sys.entity.vo.DictValueVo;
import com.cowave.hub.admin.domain.sys.repository.facade.SysDictRepositoryFacade;
import com.cowave.hub.admin.service.sys.SysDictService;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class SysDictServiceImpl implements SysDictService {
    private final SysDictRepositoryFacade dictRepositoryFacade;
    private final SysDictBiz dictBiz;

    @Override
    public Page<DictPto> list(DictQuery query, long pageIndex, long pageSize) {
        return dictRepositoryFacade.queryDictList(Access.tenantId(), query, pageIndex, pageSize);
    }

    @Override
    public DictPto info(Long id) {
        return dictRepositoryFacade.queryDictById(Access.tenantId(), id);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void create(DictCreate dictCreate) {
        SysDict dict = dictCreate.newDict();
        dict.setTenantId(Access.tenantId());
        dictBiz.create(dict);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(DictUpdate dictUpdate) {
        SysDict dict = dictUpdate.newDict();
        dict.setTenantId(Access.tenantId());
        dict.setUpdateBy(Access.userAccount());
        dict.setUpdateTime(Access.accessTime());
        dictBiz.update(dict);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Long> ids) {
        dictBiz.delete(Access.tenantId(), ids);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateStatus(DictStatusUpdate statusUpdate) {
        SysDict dict = new SysDict();
        dict.setDictId(statusUpdate.getDictId());
        dict.setStatus(statusUpdate.getStatus());
        dict.setTenantId(Access.tenantId());
        dict.setUpdateBy(Access.userAccount());
        dict.setUpdateTime(Access.accessTime());
        dictBiz.updateStatus(dict);
    }

    @Override
    public List<DictExportVo> export(DictQuery query) {
        List<DictPto> dicts = dictRepositoryFacade.queryDictExport(Access.tenantId(), query);
        return Collections.copyToList(dicts, DictExportVo::fromDict);
    }

    @Override
    public List<DictValueVo> listByType(String typeCode) {
        List<SysDict> dicts = dictRepositoryFacade.queryDictListByType(Access.tenantId(), typeCode);
        return Collections.copyToList(dicts, DictValueVo::fromDict);
    }

    @Override
    public DictValueVo getByCode(String typeCode, String dictCode) {
        SysDict dict = dictRepositoryFacade.queryDictByCode(Access.tenantId(), typeCode, dictCode);
        return dict == null ? null : DictValueVo.fromDict(dict);
    }
}
