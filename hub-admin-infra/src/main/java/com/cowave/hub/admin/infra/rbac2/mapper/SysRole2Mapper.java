package com.cowave.hub.admin.infra.rbac2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cowave.hub.admin.domain.rbac2.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface SysRole2Mapper extends BaseMapper<SysRole> {

    /**
     * 查询用户角色编码
     */
    @Select("""
            select distinct r.role_code
            from sys_user_role ur
            join sys_role r
              on r.tenant_id = ur.tenant_id
             and r.role_id = ur.role_id
            where ur.tenant_id = #{tenantId}
              and ur.user_id = #{userId}
              and r.role_status = 1
            order by r.role_code
            """)
    List<String> selectRoleCodes(@Param("tenantId") Integer tenantId,
                                 @Param("userId") Integer userId);

    /**
     * 查询当前租户角色名称
     */
    @Select("""
            select distinct r.role_name
            from sys_user_role ur
            join sys_role r on r.tenant_id = ur.tenant_id and r.role_id = ur.role_id
            where ur.tenant_id = #{tenantId} and ur.user_id = #{userId}
              and r.role_status = 1
            order by r.role_name
            """)
    List<String> selectRoleNames(@Param("tenantId") Integer tenantId,
                                 @Param("userId") Integer userId);
}
