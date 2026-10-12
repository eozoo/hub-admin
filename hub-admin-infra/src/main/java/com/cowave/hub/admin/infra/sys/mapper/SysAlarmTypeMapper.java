package com.cowave.hub.admin.infra.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cowave.hub.admin.domain.sys.entity.SysAlarmType;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.pto.AlarmTypePto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author shanhuiming
 */
@Mapper
public interface SysAlarmTypeMapper extends BaseMapper<SysAlarmType> {

    /**
     * 列表
     */
    @Select("""
            select t.*, d.template_name
            from sys_alarm_type t
            left join sys_alarm_template d on d.id = t.template_id and d.tenant_id = t.tenant_id
            ${ew.customSqlSegment}
            """)
    Page<AlarmTypePto> queryList(Page<AlarmTypePto> page, @Param(Constants.WRAPPER) Wrapper<SysAlarmType> wrapper);
}

