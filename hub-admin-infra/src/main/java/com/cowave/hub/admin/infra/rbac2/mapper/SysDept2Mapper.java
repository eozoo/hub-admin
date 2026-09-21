package com.cowave.hub.admin.infra.rbac2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cowave.hub.admin.domain.rbac2.entity.SysDept;
import com.cowave.hub.admin.domain.rbac2.entity.pto.UserDeptPto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface SysDept2Mapper extends BaseMapper<SysDept> {

    /**
     * 查询用户部门及关联岗位 ID
     */
    @Select("""
            select distinct d.dept_name, ud.post_id
            from sys_user_dept ud
            join sys_dept d on d.tenant_id = ud.tenant_id and d.dept_id = ud.dept_id
            where ud.tenant_id = #{tenantId} and ud.user_id = #{userId}
            order by d.dept_name, ud.post_id
            """)
    List<UserDeptPto> selectUserDepts(@Param("tenantId") Integer tenantId, @Param("userId") Integer userId);
}
