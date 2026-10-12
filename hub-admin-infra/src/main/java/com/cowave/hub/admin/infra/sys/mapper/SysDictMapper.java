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
import com.cowave.hub.admin.domain.sys.entity.SysDict;
import com.cowave.hub.admin.domain.sys.entity.pto.DictPto;
import com.cowave.hub.admin.domain.sys.entity.pto.DictCodePto;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface SysDictMapper extends BaseMapper<SysDict> {

    /**
     * 列表
     */
    @Select("""
            select d.*, t.type_name, t.module_code, m.module_name
            from sys_dict d
            left join sys_dict_type t on t.tenant_id = d.tenant_id and t.type_code = d.type_code
            left join sys_module m on m.tenant_id = t.tenant_id and m.module_code = t.module_code
            ${ew.customSqlSegment}
            """)
    Page<DictPto> queryList(Page<DictPto> page, @Param(Constants.WRAPPER) Wrapper<SysDict> wrapper);

    /**
     * 详情
     */
    @Select("""
            select d.*, t.type_name, t.module_code, m.module_name
            from sys_dict d
            left join sys_dict_type t on t.tenant_id = d.tenant_id and t.type_code = d.type_code
            left join sys_module m on m.tenant_id = t.tenant_id and m.module_code = t.module_code
            where d.tenant_id = #{tenantId} and d.dict_id = #{id}
            """)
    DictPto queryById(@Param("tenantId") Integer tenantId, @Param("id") Long id);

    /**
     * 导出
     */
    @Select("""
            select d.*, t.type_name, t.module_code, m.module_name
            from sys_dict d
            left join sys_dict_type t on t.tenant_id = d.tenant_id and t.type_code = d.type_code
            left join sys_module m on m.tenant_id = t.tenant_id and m.module_code = t.module_code
            ${ew.customSqlSegment}
            """)
    List<DictPto> queryExport(@Param(Constants.WRAPPER) Wrapper<SysDict> wrapper);

    /**
     * 按类型查询全部字典编码
     */
    @Select("""
            <script>
            select type_code, dict_code from sys_dict
            where tenant_id = #{tenantId} and type_code in
            <foreach collection="typeCodes" item="typeCode" open="(" separator="," close=")">#{typeCode}</foreach>
            </script>
            """)
    List<DictCodePto> queryCodesByTypes(@Param("tenantId") Integer tenantId, @Param("typeCodes") List<String> typeCodes);

    /**
     * 按类型获取启用字典
     */
    @Select("""
            select d.* from sys_dict d
            join sys_dict_type t on t.tenant_id = d.tenant_id and t.type_code = d.type_code
            where d.tenant_id = #{tenantId} and d.type_code = #{typeCode} and d.status = 1 and t.status = 1
            order by d.dict_order, d.dict_id
            """)
    List<SysDict> queryEnabledListByType(@Param("tenantId") Integer tenantId, @Param("typeCode") String typeCode);

    /**
     * 按编码获取启用字典
     */
    @Select("""
            select d.* from sys_dict d
            join sys_dict_type t on t.tenant_id = d.tenant_id and t.type_code = d.type_code
            where d.tenant_id = #{tenantId} and d.type_code = #{typeCode} and d.dict_code = #{dictCode}
              and d.status = 1 and t.status = 1
            """)
    SysDict queryEnabledByCode(@Param("tenantId") Integer tenantId, @Param("typeCode") String typeCode,
                       @Param("dictCode") String dictCode);
}
