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
package com.cowave.hub.admin.domain.rbac2.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.rbac2.entity.SysUser;
import com.cowave.hub.admin.domain.rbac2.entity.SysUserRole;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysUserRepositoryFacade;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysUserRepository extends SysUserRepositoryFacade, IService<SysUser> {

    /**
     * 授予角色
     */
    void grantRole(SysUserRole userRole);

    /**
     * 撤销角色
     */
    void removeRoles(Integer tenantId, Integer roleId, List<Integer> userIds);

    /**
     * 更新用户个人资料
     */
    void updateProfile(SysUser user);

    /**
     * 更新用户MFA密钥，空表示关闭
     */
    void updateMfa(SysUser user);

    /**
     * 更新用户头像
     */
    void updateAvatar(SysUser user);

}
