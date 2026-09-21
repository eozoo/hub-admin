package com.cowave.hub.admin.infra.auth.dao;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.auth.entity.SysUserToken;
import com.cowave.hub.admin.domain.auth.entity.SysUserTokenMenu;
import com.cowave.hub.admin.domain.auth.repository.SysUserTokenRepository;
import com.cowave.hub.admin.infra.auth.mapper.SysUserTokenMapper;
import com.cowave.hub.admin.infra.auth.mapper.SysUserTokenMenuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class SysUserTokenDao extends ServiceImpl<SysUserTokenMapper, SysUserToken> implements SysUserTokenRepository {
    private final SysUserTokenMenuMapper tokenMenuMapper;

    @Override
    public List<SysUserToken> queryByUser(Integer tenantId, Integer userId) {
        return lambdaQuery()
                .eq(SysUserToken::getTenantId, tenantId)
                .eq(SysUserToken::getUserId, userId)
                .orderByDesc(SysUserToken::getCreateTime)
                .list();
    }

    @Override
    public List<SysUserTokenMenu> queryMenus(Integer tenantId, List<Integer> tokenIds) {
        if (tokenIds.isEmpty()) {
            return List.of();
        }
        return tokenMenuMapper.selectList(new LambdaQueryWrapper<SysUserTokenMenu>()
                .eq(SysUserTokenMenu::getTenantId, tenantId)
                .in(SysUserTokenMenu::getTokenId, tokenIds));
    }

    @Override
    public SysUserToken queryOwned(Integer tenantId, Integer userId, Integer tokenId) {
        return lambdaQuery()
                .eq(SysUserToken::getTenantId, tenantId)
                .eq(SysUserToken::getUserId, userId)
                .eq(SysUserToken::getTokenId, tokenId)
                .one();
    }

    @Override
    public void create(SysUserToken token, List<SysUserTokenMenu> menus) {
        save(token);
        if (!menus.isEmpty()) {
            tokenMenuMapper.insertBatch(token.getTokenId(), menus);
        }
    }

    @Override
    public void delete(Integer tenantId, Integer userId, Integer tokenId) {
        tokenMenuMapper.delete(new LambdaUpdateWrapper<SysUserTokenMenu>()
                .eq(SysUserTokenMenu::getTenantId, tenantId)
                .eq(SysUserTokenMenu::getTokenId, tokenId));
        lambdaUpdate()
                .eq(SysUserToken::getTenantId, tenantId)
                .eq(SysUserToken::getUserId, userId)
                .eq(SysUserToken::getTokenId, tokenId)
                .remove();
    }
}
