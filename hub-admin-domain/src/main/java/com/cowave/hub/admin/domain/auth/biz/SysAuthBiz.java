package com.cowave.hub.admin.domain.auth.biz;

import com.cowave.hub.admin.domain.auth.entity.SysAuthIdentity;
import com.cowave.hub.admin.domain.auth.entity.SysAuthLdap;
import com.cowave.hub.admin.domain.auth.entity.SysAuthPasswd;
import com.cowave.hub.admin.domain.auth.entity.SysAuthProvider;

/**
 * @author shanhuiming
 */
public interface SysAuthBiz {

    /**
     * 创建密码
     */
    void createPasswd(SysAuthPasswd passwd);

    /**
     * 修改密码
     */
    void changePasswd(SysAuthPasswd passwd);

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
     * 修改OAuth提供方配置
     */
    void saveOauthProvider(SysAuthProvider provider);

    /**
     * 修改指定提供方的身份状态
     */
    void updateProviderIdentityStatus(SysAuthIdentity identity);

    /**
     * 删除指定提供方的身份绑定
     */
    void deleteProviderIdentity(Integer providerId, Long identityId);

}
