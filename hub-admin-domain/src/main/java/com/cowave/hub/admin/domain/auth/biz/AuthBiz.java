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
package com.cowave.hub.admin.domain.auth.biz;

import com.cowave.hub.admin.domain.auth.entity.SysAuthIdentity;
import com.cowave.hub.admin.domain.auth.entity.SysAuthLdap;
import com.cowave.hub.admin.domain.auth.entity.SysAuthPasswd;
import com.cowave.hub.admin.domain.auth.entity.SysAuthProvider;

/**
 * @author shanhuiming
 */
public interface AuthBiz {

    /**
     * 创建密码
     */
    void createPasswd(SysAuthPasswd passwd);

    /**
     * 修改密码
     */
    void changePasswd(SysAuthPasswd passwd);

    /**
     * 管理员重置密码，允许尚未设置本地密码
     */
    void resetPasswd(SysAuthPasswd passwd);

    /**
     * 创建身份信息
     */
    void createIdentity(SysAuthIdentity identity);

    /**
     * 更新身份信息
     */
    void updateIdentity(SysAuthIdentity identity);

    /**
     * 修改LDAP配置
     */
    void saveLdap(SysAuthLdap config);

    /**
     * 修改LDAP身份状态
     */
    void updateLdapIdentityStatus(SysAuthIdentity identity);

    /**
     * 删除LDAP身份绑定
     */
    void deleteLdapIdentity(Integer ldapId, Long identityId);

    /**
     * 修改OAuth认证方配置
     */
    void saveOauthProvider(SysAuthProvider provider);

    /**
     * 修改指定认证方的身份状态
     */
    void updateProviderIdentityStatus(SysAuthIdentity identity);

    /**
     * 删除指定认证方的身份绑定
     */
    void deleteProviderIdentity(Integer providerId, Long identityId);

}
