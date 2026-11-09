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
import com.cowave.hub.admin.domain.rbac.entity.vo.ScopeTokenVo;
import com.cowave.hub.admin.domain.rbac.entity.SysScope;
import com.cowave.hub.admin.domain.rbac.entity.vo.ScopeVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.MenuVo;
import com.cowave.hub.admin.domain.rbac.entity.command.ScopeCreate;
import com.cowave.hub.admin.domain.rbac.entity.command.ScopeInfoUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.ScopeNameUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.ScopeReferenceCancel;
import com.cowave.hub.admin.domain.rbac.entity.vo.ScopeRoleVo;
import com.cowave.hub.admin.domain.rbac.entity.query.ScopeQuery;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface ScopeService {

    /**
     * 列表
     */
    Page<SysScope> list(ScopeQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    ScopeVo info(Integer scopeId);

    /**
     * 新增
     */
    void create(ScopeCreate scopeCreate);

    /**
     * 删除
     */
    void delete(List<Integer> scopeIds);

    /**
     * 修改
     */
    void update(ScopeNameUpdate nameUpdate);

    /**
     * 修改权限内容
     */
    void updateContent(ScopeInfoUpdate infoUpdate);

    /**
     * 角色引用
     */
    List<ScopeRoleVo> roleReferences(Integer scopeId);

    /**
     * 令牌引用
     */
    List<ScopeTokenVo> tokenReferences(Integer scopeId);

    /**
     * 解除角色引用
     */
    void cancelRoleReferences(ScopeReferenceCancel referenceCancel);

    /**
     * 适用菜单选项
     */
    List<MenuVo> menuOptions();
}
