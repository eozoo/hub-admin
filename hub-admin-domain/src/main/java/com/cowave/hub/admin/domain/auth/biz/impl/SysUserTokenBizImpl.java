package com.cowave.hub.admin.domain.auth.biz.impl;

import com.cowave.hub.admin.domain.auth.biz.SysUserTokenBiz;
import com.cowave.hub.admin.domain.auth.entity.SysUserToken;
import com.cowave.hub.admin.domain.auth.entity.SysUserTokenMenu;
import com.cowave.hub.admin.domain.auth.repository.SysUserTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;


/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class SysUserTokenBizImpl implements SysUserTokenBiz {
    private final SysUserTokenRepository userTokenRepository;

    @Override
    public void create(SysUserToken token, List<SysUserTokenMenu> menus) {
        userTokenRepository.save(token);
        userTokenRepository.createMenus(token.getTokenId(), menus);
    }

    @Override
    public void updateValue(SysUserToken token) {
        userTokenRepository.updateById(token);
    }

    @Override
    public void delete(Integer tenantId, Integer userId, Integer tokenId) {
        boolean deleted = userTokenRepository.delete(tenantId, userId, tokenId);
        if (deleted) {
            userTokenRepository.deleteMenus(tenantId, tokenId);
        }
    }
}
