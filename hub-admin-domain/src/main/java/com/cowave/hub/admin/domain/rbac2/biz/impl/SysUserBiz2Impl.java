package com.cowave.hub.admin.domain.rbac2.biz.impl;

import com.cowave.hub.admin.domain.rbac2.biz.SysUserBiz;
import com.cowave.hub.admin.domain.rbac2.entity.SysUser;
import com.cowave.hub.admin.domain.rbac2.entity.SysUserRole;
import com.cowave.hub.admin.domain.rbac2.repository.SysUserRepository;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@RequiredArgsConstructor
@Component
public class SysUserBiz2Impl implements SysUserBiz {
    private final SysUserRepository userRepository;

    @Override
    public void createUser(SysUser user) {
        boolean accountConflict = userRepository.accountConflict(user.getUserAccount());
        HttpAsserts.isFalse(accountConflict,
                BAD_REQUEST, "{admin.user.account.conflict}", user.getUserAccount());
        userRepository.save(user);
    }

    @Override
    public void grantRole(SysUserRole userRole) {
        userRepository.grantRole(userRole);
    }

    @Override
    public void updateProfile(SysUser user) {
        userRepository.updateProfile(user);
    }

    @Override
    public void updateMfa(Integer userId, String mfaKey) {
        userRepository.updateMfa(userId, mfaKey);
    }
}
