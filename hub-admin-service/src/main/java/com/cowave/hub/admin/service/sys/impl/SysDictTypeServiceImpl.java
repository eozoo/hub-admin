package com.cowave.hub.admin.service.sys.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.biz.SysDictBiz;
import com.cowave.hub.admin.domain.sys.entity.SysDictType;
import com.cowave.hub.admin.domain.sys.entity.command.DictTypeCreate;
import com.cowave.hub.admin.domain.sys.entity.command.DictTypeUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.DictTypeStatusUpdate;
import com.cowave.hub.admin.domain.sys.entity.query.DictTypeQuery;
import com.cowave.hub.admin.domain.sys.repository.facade.SysDictRepositoryFacade;
import com.cowave.hub.admin.service.sys.SysDictTypeService;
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
public class SysDictTypeServiceImpl implements SysDictTypeService {
    private final SysDictBiz dictBiz;
    private final SysDictRepositoryFacade dictRepositoryFacade;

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
