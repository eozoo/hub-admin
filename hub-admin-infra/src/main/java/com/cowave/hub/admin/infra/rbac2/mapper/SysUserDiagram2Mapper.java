package com.cowave.hub.admin.infra.rbac2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cowave.hub.admin.domain.rbac2.entity.SysUserDiagram;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface SysUserDiagram2Mapper extends BaseMapper<SysUserDiagram> {

    /**
     * 查询当前租户汇报对象名称
     */
    @Select("""
            select distinct u.user_name
            from sys_user_diagram diagram
            join sys_user u on u.user_id = diagram.parent_id and u.is_delete = 0
            where diagram.tenant_id = #{tenantId} and diagram.user_id = #{userId}
            order by u.user_name
            """)
    List<String> selectParentNames(@Param("tenantId") Integer tenantId,
                                   @Param("userId") Integer userId);
}
