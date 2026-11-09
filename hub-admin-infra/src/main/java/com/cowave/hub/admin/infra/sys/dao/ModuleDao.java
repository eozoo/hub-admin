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
package com.cowave.hub.admin.infra.sys.dao;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.sys.entity.SysModule;
import com.cowave.hub.admin.domain.sys.repository.ModuleRepository;
import com.cowave.hub.admin.infra.sys.mapper.ModuleMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
public class ModuleDao extends ServiceImpl<ModuleMapper, SysModule> implements ModuleRepository {

    @Override
    public List<SysModule> queryList(Integer tenantId) {
        return lambdaQuery()
                .eq(SysModule::getTenantId, tenantId)
                .orderByAsc(SysModule::getModuleOrder)
                .orderByAsc(SysModule::getModuleId)
                .list();
    }

    @Override
    public SysModule queryByCode(Integer tenantId, String moduleCode) {
        return lambdaQuery().eq(SysModule::getTenantId, tenantId)
                .eq(SysModule::getModuleCode, moduleCode).one();
    }
}
