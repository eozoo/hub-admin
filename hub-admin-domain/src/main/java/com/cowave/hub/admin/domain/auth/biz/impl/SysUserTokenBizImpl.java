package com.cowave.hub.admin.domain.auth.biz.impl;

import com.cowave.hub.admin.domain.auth.biz.SysUserTokenBiz;
import com.cowave.hub.admin.domain.auth.entity.SysUserToken;
import com.cowave.hub.admin.domain.auth.entity.SysUserTokenMenu;
import com.cowave.hub.admin.domain.auth.repository.SysUserTokenRepository;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class SysUserTokenBizImpl implements SysUserTokenBiz {
    private final SysUserTokenRepository userTokenRepository;

    @Override
    public void create(SysUserToken token, List<SysUserTokenMenu> menus) {
        HttpAsserts.isTrue(token.getExpireTime() == null || token.getExpireTime().after(token.getCreateTime()),
                BAD_REQUEST, "{admin.auth.api.expiry.invalid}");
        userTokenRepository.create(token, menus);
    }

    @Override
    public void updateValue(SysUserToken token) {
        userTokenRepository.updateById(token);
    }

    @Override
    public void delete(Integer tenantId, Integer userId, Integer tokenId) {
        userTokenRepository.delete(tenantId, userId, tokenId);
    }
}
