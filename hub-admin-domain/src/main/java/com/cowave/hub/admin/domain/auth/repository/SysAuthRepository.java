package com.cowave.hub.admin.domain.auth.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.auth.entity.SysAuthIdentity;
import com.cowave.hub.admin.domain.auth.entity.SysAuthLdap;
import com.cowave.hub.admin.domain.auth.entity.SysAuthPasswd;
import com.cowave.hub.admin.domain.auth.entity.SysAuthProvider;
import com.cowave.hub.admin.domain.auth.repository.facade.SysAuthRepositoryFacade;

/**
 * @author shanhuiming
 */
public interface SysAuthRepository extends SysAuthRepositoryFacade, IService<SysAuthIdentity> {

    /**
     * 创建密码
     */
    void createPasswd(SysAuthPasswd passwd);

    /**
     * 失效用户当前密码
     */
    int invalidateCurrentPasswd(SysAuthPasswd passwd);

    /**
     * 创建LDAP配置
     */
    void createLdap(SysAuthLdap config);

    /**
     * 修改LDAP配置
     */
    void updateLdap(SysAuthLdap config);

    /**
     * 修改LDAP身份状态
     */
    void updateLdapIdentityStatus(SysAuthIdentity identity);

    /**
     * 删除LDAP身份绑定
     */
    void deleteLdapIdentity(Integer ldapId, Long identityId);

    /**
     * 创建OAuth认证方配置
     */
    void createOauthProvider(SysAuthProvider provider);

    /**
     * 修改OAuth认证方配置
     */
    void updateOauthProvider(SysAuthProvider provider);

    /**
     * 修改指定认证方的身份状态
     */
    void updateProviderIdentityStatus(SysAuthIdentity identity);

    /**
     * 删除指定认证方的身份绑定
     */
    void deleteProviderIdentity(Integer providerId, Long identityId);

}
