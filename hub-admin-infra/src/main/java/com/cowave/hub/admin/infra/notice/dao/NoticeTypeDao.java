package com.cowave.hub.admin.infra.notice.dao;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTypeChannel;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.repository.NoticeTypeRepository;
import com.cowave.hub.admin.infra.notice.mapper.NoticeTypeChannelMapper;
import com.cowave.hub.admin.infra.notice.mapper.NoticeTypeMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

/**
 * @author shanhuiming
 */
@Repository
@RequiredArgsConstructor
public class NoticeTypeDao extends ServiceImpl<NoticeTypeMapper, SysNoticeType> implements NoticeTypeRepository {
    private final NoticeTypeChannelMapper typeChannelMapper;

    @Override
    public Page<SysNoticeType> queryList(Integer tenantId, String keyword, long pageIndex, long pageSize) {
        return lambdaQuery().eq(SysNoticeType::getTenantId, tenantId)
                .eq(SysNoticeType::getIsDeleted, 0)
                .and(StringUtils.isNotBlank(keyword), q -> q.like(SysNoticeType::getTypeName, keyword)
                        .or().like(SysNoticeType::getTypeCode, keyword))
                .orderByAsc(SysNoticeType::getTypeId)
                .page(new Page<>(pageIndex, pageSize));
    }

    @Override
    public SysNoticeType queryById(Integer tenantId, Long id) {
        return lambdaQuery().eq(SysNoticeType::getTenantId, tenantId)
                .eq(SysNoticeType::getTypeId, id).one();
    }

    @Override
    public boolean codeConflict(Integer tenantId, String typeCode, Long excludeId) {
        return lambdaQuery().eq(SysNoticeType::getTenantId, tenantId)
                .eq(SysNoticeType::getTypeCode, typeCode)
                .eq(SysNoticeType::getIsDeleted, 0)
                .ne(excludeId != null, SysNoticeType::getTypeId, excludeId).exists();
    }

    @Override
    public SysNoticeTypeChannel queryPolicy(Integer tenantId, Long typeId, NoticeChannelType channelType) {
        return typeChannelMapper.selectOne(new LambdaQueryWrapper<SysNoticeTypeChannel>()
                .eq(SysNoticeTypeChannel::getTenantId, tenantId)
                .eq(SysNoticeTypeChannel::getTypeId, typeId)
                .eq(SysNoticeTypeChannel::getChannelType, channelType));
    }

    @Override
    public void updateType(SysNoticeType type) {
        lambdaUpdate().eq(SysNoticeType::getTenantId, type.getTenantId())
                .eq(SysNoticeType::getTypeId, type.getTypeId())
                .eq(SysNoticeType::getIsDeleted, 0)
                .set(SysNoticeType::getTypeName, type.getTypeName())
                .set(SysNoticeType::getTypeCode, type.getTypeCode())
                .set(SysNoticeType::getStatus, type.getStatus())
                .set(SysNoticeType::getUpdateBy, type.getUpdateBy())
                .set(SysNoticeType::getUpdateTime, type.getUpdateTime()).update();
    }

    @Override
    public void deleteType(Integer tenantId, Long id) {
        lambdaUpdate().eq(SysNoticeType::getTenantId, tenantId)
                .eq(SysNoticeType::getTypeId, id)
                .set(SysNoticeType::getIsDeleted, 1).update();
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

    @Override
    public SysNoticeType queryByCode(Integer tenantId, String typeCode) {
        return lambdaQuery().eq(SysNoticeType::getTenantId, tenantId)
                .eq(SysNoticeType::getTypeCode, typeCode)
                .eq(SysNoticeType::getIsDeleted, 0).one();
    }

}
