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
import com.cowave.hub.admin.domain.rbac.entity.SysRole;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleCreate;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleTemplateUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleStatusUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleMenuUpdate;
import com.cowave.hub.admin.domain.rbac.entity.command.RoleUserUpdate;
import com.cowave.hub.admin.domain.rbac.entity.query.RoleQuery;
import com.cowave.hub.admin.domain.rbac.entity.query.RoleUserQuery;
import com.cowave.hub.admin.domain.rbac.entity.dto.RoleUserDto;
import com.cowave.hub.admin.domain.rbac.entity.dto.RoleNameDto;
import com.cowave.hub.admin.domain.rbac.entity.vo.RoleInfoVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.RoleMenuVo;
import com.cowave.hub.admin.domain.rbac.entity.vo.RoleExportVo;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface RoleService {

    /**
     * 列表
     */
    Page<SysRole> list(RoleQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    RoleInfoVo info(Integer roleId);

    /**
     * 新增
     */
    void add(RoleCreate roleCreate);

    /**
     * 删除
     */
    void delete(List<Integer> roleIds);

    /**
     * 修改
     */
    void update(RoleUpdate roleUpdate);

    /**
     * 修改状态
     */
    void updateStatus(RoleStatusUpdate statusUpdate);

    /**
     * 菜单授权选项
     */
    List<RoleMenuVo> menuOptions(Integer roleId);

    /**
     * 修改菜单授权
     */
    void updateMenus(RoleMenuUpdate roleUpdate);

    /**
     * 导出
     */
    List<RoleExportVo> export(RoleQuery query);

    /**
     * 角色模板选项
     */
    List<SysRole> templateOptions();

    /**
     * 设置角色模板
     */
    void updateTemplates(RoleTemplateUpdate templateUpdate);

    /**
     * 授权成员
     */
    void grantUser(RoleUserUpdate roleUpdate);

    /**
     * 移除成员
     */
    void cancelUser(RoleUserUpdate roleUpdate);

    /**
     * 用户列表（已授权）
     */
    Page<RoleUserDto> getAuthedUser(RoleUserQuery query, long pageIndex, long pageSize);

    /**
     * 用户列表（未授权）
     */
    Page<RoleUserDto> getUnAuthedUser(RoleUserQuery query, long pageIndex, long pageSize);

    /**
     * 角色名称
     */
    List<String> getNames(List<Integer> roleIds);

    /**
     * 角色选项
     */
    List<RoleNameDto> roleOptions();

}
