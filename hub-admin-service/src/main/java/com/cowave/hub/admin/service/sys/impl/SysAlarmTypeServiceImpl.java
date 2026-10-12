package com.cowave.hub.admin.service.sys.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.biz.SysAlarmTypeBiz;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmType;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTypeCreate;
import com.cowave.hub.admin.domain.sys.entity.command.AlarmTypeUpdate;
import com.cowave.hub.admin.domain.sys.entity.pto.AlarmTypePto;
import com.cowave.hub.admin.domain.sys.entity.query.AlarmTypeQuery;
import com.cowave.hub.admin.domain.sys.repository.facade.SysAlarmTypeRepositoryFacade;
import com.cowave.hub.admin.service.sys.SysAlarmTypeService;
import com.cowave.zoo.framework.access.Access;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class SysAlarmTypeServiceImpl implements SysAlarmTypeService {
    private final SysAlarmTypeBiz alarmTypeBiz;
    private final SysAlarmTypeRepositoryFacade alarmTypeRepositoryFacade;

    @Override
    public Page<AlarmTypePto> list(AlarmTypeQuery query, long pageIndex, long pageSize) {
        return alarmTypeRepositoryFacade.queryList(Access.tenantId(), query, pageIndex, pageSize);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void create(AlarmTypeCreate typeCreate) {
        SysAlarmType type = typeCreate.newAlarmType();
        type.setTenantId(Access.tenantId());
        alarmTypeBiz.create(type);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(AlarmTypeUpdate typeUpdate) {
        SysAlarmType type = typeUpdate.newAlarmType();
        type.setTenantId(Access.tenantId());
        type.setUpdateBy(Access.userAccount());
        type.setUpdateTime(Access.accessTime());
        alarmTypeBiz.update(type);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(Long id) {
        alarmTypeBiz.delete(Access.tenantId(), id);
    }
}
