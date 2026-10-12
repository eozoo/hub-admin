package com.cowave.hub.admin.infra.notice.dao;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeChannel;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.repository.NoticeChannelRepository;
import com.cowave.hub.admin.infra.notice.mapper.NoticeChannelMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class NoticeChannelDao extends ServiceImpl<NoticeChannelMapper, SysNoticeChannel> implements NoticeChannelRepository {

    @Override
    public List<SysNoticeChannel> queryList(Integer tenantId, Long typeId) {
        return lambdaQuery().eq(SysNoticeChannel::getTenantId, tenantId)
                .eq(SysNoticeChannel::getTypeId, typeId)
                .orderByAsc(SysNoticeChannel::getChannelType).list();
    }

    @Override
    public SysNoticeChannel queryByType(Integer tenantId, Long typeId, NoticeChannelType channelType) {
        return lambdaQuery().eq(SysNoticeChannel::getTenantId, tenantId)
                .eq(SysNoticeChannel::getTypeId, typeId)
                .eq(SysNoticeChannel::getChannelType, channelType).one();
    }

    @Override
    public void updateConfig(SysNoticeChannel channel) {
        lambdaUpdate().eq(SysNoticeChannel::getTenantId, channel.getTenantId())
                .eq(SysNoticeChannel::getTypeId, channel.getTypeId())
                .eq(SysNoticeChannel::getChannelType, channel.getChannelType())
                .set(SysNoticeChannel::getChannelName, channel.getChannelName())
                .set(SysNoticeChannel::getStatus, channel.getStatus())
                .set(SysNoticeChannel::getRemark, channel.getRemark())
                .set(SysNoticeChannel::getConfigJson, channel.getConfigJson(),
                        "typeHandler=com.cowave.zoo.framework.support.mybatis.handler.JsonObjectHandler")
                .set(SysNoticeChannel::getUpdateBy, channel.getUpdateBy())
                .set(SysNoticeChannel::getUpdateTime, channel.getUpdateTime())
                .update();
    }

}
