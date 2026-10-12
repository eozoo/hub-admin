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
package com.cowave.hub.admin.infra.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cowave.hub.admin.domain.sys.entity.SysConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Insert;

import java.util.Date;

/**
 * @author shanhuiming
 */
@Mapper
public interface SysConfigMapper extends BaseMapper<SysConfig> {

    /**
     * 恢复系统模板，已有配置保留创建信息，不删除自定义配置
     */
    @Insert("""
            insert into sys_config (tenant_id, config_name, config_key, config_value, value_type,
                value_parser, is_default, is_template, status, remark, create_by, create_time, update_by, update_time)
            select #{tenantId}, c.config_name, c.config_key, c.config_value, c.value_type,
                c.value_parser, c.is_default, 0, c.status, c.remark, #{operator}, #{operationTime}, #{operator}, #{operationTime}
            from sys_config c join sys_tenant t on t.tenant_id = c.tenant_id
            where t.tenant_code = 'hub' and t.is_delete = 0 and c.is_template = 1
              and t.tenant_id != #{tenantId}
            on conflict (tenant_id, config_key) do update set
                config_name = excluded.config_name, config_value = excluded.config_value,
                value_type = excluded.value_type, value_parser = excluded.value_parser,
                is_default = excluded.is_default, is_template = excluded.is_template,
                status = excluded.status, remark = excluded.remark,
                update_by = excluded.update_by, update_time = excluded.update_time
            """)
    void resetTenantConfig(@Param("tenantId") Integer tenantId, @Param("operator") String operator,
                           @Param("operationTime") Date operationTime);
}
