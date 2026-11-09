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
package com.cowave.hub.admin.domain.auth.remote;

import com.cowave.hub.admin.domain.auth.entity.SysAuthIdentity;
import com.cowave.hub.admin.domain.auth.entity.SysAuthLdap;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface LdapRemote {

    /**
     * 验证LDAP配置
     */
    void validConfig(SysAuthLdap config);

    /**
     * 验证用户密码
     */
    boolean authenticate(SysAuthLdap config, String userAccount, String password);

    /**
     * 查询LDAP用户
     */
    List<SysAuthIdentity> searchUser(SysAuthLdap config, String userAccount);
}
