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
package com.cowave.hub.admin.service.rbac;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.rbac.entity.vo.TenantInfoVo;
import com.cowave.hub.admin.domain.rbac.entity.command.*;
import com.cowave.hub.admin.domain.rbac.entity.query.TenantQuery;
import com.cowave.hub.admin.domain.rbac.entity.vo.TenantManagerVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.TenantOptionsVo;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface TenantService {

    /**
     * 列表
     */
    Page<TenantInfoVo> list(TenantQuery query, long pageIndex, long pageSize) throws Exception;

    /**
     * 详情
     */
    TenantInfoVo info(Integer tenantId) throws Exception;

    /**
     * 新增
     */
    void create(TenantCreate tenantCreate);

    /**
     * 修改
     */
    void update(TenantUpdate tenantUpdate);

    /**
     * 修改状态
     */
    void updateStatus(TenantStatusUpdate statusUpdate);

    /**
     * 租户选项
     */
    List<TenantOptionsVo> tenantOptions();

    /**
     * 管理员列表
     */
    Page<TenantManagerVo> listManager(Integer tenantId, long pageIndex, long pageSize);

    /**
     * 授权管理员
     */
    void grantManager(TenantManagerGrant managerGrant);

    /**
     * 移除管理员
     */
    void removeManager(TenantManagerRemove managerRemove);

    /**
     * 管理员选项（未授权）
     */
    List<TenantManagerVo> managerOptions(String keyword);
}
