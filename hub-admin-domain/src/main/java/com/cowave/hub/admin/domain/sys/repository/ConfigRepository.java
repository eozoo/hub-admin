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
package com.cowave.hub.admin.domain.sys.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.sys.entity.SysConfig;
import com.cowave.hub.admin.domain.sys.repository.facade.ConfigRepositoryFacade;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface ConfigRepository extends ConfigRepositoryFacade, IService<SysConfig> {

    /**
     * 删除
     */
    void deleteConfigs(Integer tenantId, List<Integer> ids);

    /**
     * 修改
     */
    void updateConfig(SysConfig config);

    /**
     * 修改状态
     */
    void updateStatus(SysConfig config);

    /**
     * 重置
     */
    void resetTenantConfig(Integer tenantId, String operator, Date operationTime);
}
