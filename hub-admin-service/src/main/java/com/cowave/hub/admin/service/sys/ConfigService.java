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
package com.cowave.hub.admin.service.sys;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysConfig;
import com.cowave.hub.admin.domain.sys.entity.command.ConfigCreate;
import com.cowave.hub.admin.domain.sys.entity.command.ConfigUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.ConfigStatusUpdate;
import com.cowave.hub.admin.domain.sys.entity.query.ConfigQuery;
import com.cowave.hub.admin.domain.sys.entity.vo.ConfigExportVo;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface ConfigService {

    /**
     * 列表
     */
    Page<SysConfig> list(ConfigQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    SysConfig info(Integer id);

    /**
     * 新增
     */
    void create(ConfigCreate configCreate);

    /**
     * 删除
     */
    void delete(List<Integer> ids);

    /**
     * 修改
     */
    void update(ConfigUpdate configUpdate);

    /**
     * 修改状态
     */
    void updateStatus(ConfigStatusUpdate statusUpdate);

    /**
     * 导出
     */
    List<ConfigExportVo> export(ConfigQuery query);

    /**
     * 重置
     */
    void reset();

    /**
     * 获取当前租户配置值
     */
    <T> T queryConfigValue(String configKey);
}
