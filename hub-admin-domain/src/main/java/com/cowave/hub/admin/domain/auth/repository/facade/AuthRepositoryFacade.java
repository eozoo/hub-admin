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
package com.cowave.hub.admin.domain.auth.repository.facade;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.auth.entity.SysAuthIdentity;
import com.cowave.hub.admin.domain.auth.entity.SysAuthLdap;
import com.cowave.hub.admin.domain.auth.entity.SysAuthPasswd;
import com.cowave.hub.admin.domain.auth.entity.SysAuthProvider;
import com.cowave.hub.admin.domain.auth.enums.ProviderCode;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface AuthRepositoryFacade {

    /**
     * 按id查询身份
     */
    SysAuthIdentity queryIdentityById(Long identityId);

    /**
     * 用户当前有效密码
     */
    SysAuthPasswd queryCurrentPasswd(Integer userId, Date queryTime);

    /**
     * 获取LDAP配置
     */
    SysAuthLdap queryLdap();

    /**
     * 标识查询LDAP身份
     */
    SysAuthIdentity queryLdapIdentity(Integer ldapId, String externalSubject);

    /**
     * LDAP用户列表
     */
    Page<SysAuthIdentity> queryLdapUsers(Integer ldapId, String userAccount, Page<SysAuthIdentity> page);

    /**
     * 按认证方编码查询配置
     */
    SysAuthProvider queryOauthProviderByCode(ProviderCode providerCode);

    /**
     * 按认证方ID查询OAuth配置
     */
    SysAuthProvider queryOauthProviderById(Integer providerId);

    /**
     * 按认证方和身份标识查询
     */
    SysAuthIdentity queryProviderIdentity(Integer providerId, String externalSubject);

    /**
     * 查询认证方OAuth身份列表
     */
    Page<SysAuthIdentity> queryProviderUsers(Integer providerId, String userAccount, Page<SysAuthIdentity> page);

    /**
     * 获取账号绑定信息
     */
    List<SysAuthIdentity> queryUserProviderIdentities(Integer userId);

    /**
     * 查询用户LDAP身份
     */
    SysAuthIdentity queryUserLdapIdentity(Integer ldapId, Integer userId);

    /**
     * OAuth认证方配置
     */
    List<SysAuthProvider> queryOauthProviders();

    /**
     * 查询已启用的OAuth认证方
     */
    List<SysAuthProvider> queryEnabledOauthProviders();

    /**
     * 查询用户已启用的认证方身份
     */
    List<SysAuthIdentity> queryProviderIdentities(Integer providerId, List<Integer> userIds);

}
