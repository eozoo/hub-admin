package com.cowave.hub.admin.domain.sys.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmType;
import com.cowave.hub.admin.domain.sys.repository.facade.SysAlarmTypeRepositoryFacade;

/**
 * @author shanhuiming
 */
public interface SysAlarmTypeRepository extends SysAlarmTypeRepositoryFacade, IService<SysAlarmType> {

    /**
     * 修改
     */
    void updateType(SysAlarmType type);

    /**
     * 删除
     */
    void deleteType(Integer tenantId, Long id);
}
