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
package com.cowave.hub.admin.infra.notice.dao;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeTypeChannel;
import com.cowave.hub.admin.infra.notice.mapper.NoticeTypeChannelMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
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
    private final NoticeTypeChannelMapper typeChannelMapper;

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
    public SysNoticeTypeChannel queryPolicy(Integer tenantId, Long typeId, NoticeChannelType channelType) {
        return typeChannelMapper.selectOne(new LambdaQueryWrapper<SysNoticeTypeChannel>()
                .eq(SysNoticeTypeChannel::getTenantId, tenantId)
                .eq(SysNoticeTypeChannel::getTypeId, typeId)
                .eq(SysNoticeTypeChannel::getChannelType, channelType));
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

    @Override
    public void createPolicy(SysNoticeTypeChannel channel) {
        typeChannelMapper.insert(channel);
    }

    @Override
    public void updatePolicy(SysNoticeTypeChannel channel) {
        typeChannelMapper.update(null, new LambdaUpdateWrapper<SysNoticeTypeChannel>()
                .eq(SysNoticeTypeChannel::getTenantId, channel.getTenantId())
                .eq(SysNoticeTypeChannel::getTypeId, channel.getTypeId())
                .eq(SysNoticeTypeChannel::getChannelType, channel.getChannelType())
                .set(SysNoticeTypeChannel::getRecordMode, channel.getRecordMode())
                .set(SysNoticeTypeChannel::getRetryEnabled, channel.getRetryEnabled())
                .set(SysNoticeTypeChannel::getMaxRetries, channel.getMaxRetries())
                .set(SysNoticeTypeChannel::getRetryInterval, channel.getRetryInterval())
                .set(SysNoticeTypeChannel::getRetryPolicy, channel.getRetryPolicy())
                .set(SysNoticeTypeChannel::getUpdateBy, channel.getUpdateBy())
                .set(SysNoticeTypeChannel::getUpdateTime, channel.getUpdateTime()));
    }
}
