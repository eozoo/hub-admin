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
package com.cowave.hub.admin.domain.rbac2.repository.facade;

import com.cowave.hub.admin.domain.rbac2.entity.SysUserDept;

import com.cowave.hub.admin.domain.rbac2.entity.SysUser;
import com.cowave.hub.admin.domain.rbac2.entity.pto.UserNamePto;
import com.cowave.hub.admin.domain.rbac2.entity.vo.TenantManagerVo;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface SysUserRepositoryFacade {

    /**
     * 按id查询用户
     */
    SysUser queryById(Integer userId);

    /**
     * ID批量查询用户名称
     */
    List<SysUser> queryByIds(List<Integer> userIds);

    /**
     * 按账号查询用户
     */
    SysUser queryByAccount(String userAccount);

    /**
     * 按编码查询用户
     */
    SysUser queryByCode(Integer tenantId, String userCode);

    /**
     * 检查账号是否已被使用，包含逻辑删除用户
     */
    boolean accountConflict(String userAccount);

    /**
     * 查询可授予租户管理员的账号，上限20条
     */
    List<TenantManagerVo> queryManagerCandidates(String keyword);

    /**
     * 查询用户汇报对象名称
     */
    List<String> queryParentNames(Integer tenantId, Integer userId);

    /**
     * 按范围查询接收人
     */
    List<UserNamePto> queryRecipients(Integer tenantId, boolean all,
                                      List<Integer> userIds, List<Integer> deptIds, List<Integer> roleIds);

    /**
     * 按id查询用户联系方式，tenantId 为空时不限制租户成员范围
     */
    List<SysUser> queryContactsByIds(Integer tenantId, List<Integer> userIds);

    /**
     * 按id查询用户名称
     */
    List<UserNamePto> queryUserOptions(Integer tenantId, List<Integer> userIds);

    /**
     * 查询通讯录用户选项
     */
    List<UserNamePto> queryUserOptions(Integer tenantId);

    /**
     * 查询用户部门归属
     */
    List<SysUserDept> queryDeptMemberships(Integer tenantId);

}
