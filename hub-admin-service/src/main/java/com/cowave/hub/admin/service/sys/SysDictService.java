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
import com.cowave.hub.admin.domain.sys.entity.command.DictCreate;
import com.cowave.hub.admin.domain.sys.entity.command.DictUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.DictStatusUpdate;
import com.cowave.hub.admin.domain.sys.entity.query.DictQuery;
import com.cowave.hub.admin.domain.sys.entity.pto.DictPto;
import com.cowave.hub.admin.domain.sys.entity.vo.DictExportVo;
import com.cowave.hub.admin.domain.sys.entity.vo.DictValueVo;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysDictService {

    /**
     * 列表
     */
    Page<DictPto> list(DictQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    DictPto info(Long id);

    /**
     * 新增
     */
    void create(DictCreate dictCreate);

    /**
     * 修改
     */
    void update(DictUpdate dictUpdate);

    /**
     * 删除
     */
    void delete(List<Long> ids);

    /**
     * 修改状态
     */
    void updateStatus(DictStatusUpdate statusUpdate);

    /**
     * 导出
     */
    List<DictExportVo> export(DictQuery query);

    /**
     * 按类型编码获取
     */
    List<DictValueVo> listByType(String typeCode);

    /**
     * 按字典编码获取
     */
    DictValueVo getByCode(String typeCode, String dictCode);
}
