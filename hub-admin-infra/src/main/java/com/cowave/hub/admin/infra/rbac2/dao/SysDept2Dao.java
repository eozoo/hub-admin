package com.cowave.hub.admin.infra.rbac2.dao;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.rbac2.entity.SysDept;
import com.cowave.hub.admin.domain.rbac2.entity.pto.UserDeptPto;
import com.cowave.hub.admin.domain.rbac2.repository.SysDeptRepository;
import com.cowave.hub.admin.infra.rbac2.mapper.SysDept2Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
public class SysDept2Dao extends ServiceImpl<SysDept2Mapper, SysDept> implements SysDeptRepository {

    @Override
    public List<UserDeptPto> queryUserDepts(Integer tenantId, Integer userId) {
        return baseMapper.selectUserDepts(tenantId, userId);
    }
}
