package com.cowave.hub.admin.service.notice.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.notice.biz.NoticeChannelBiz;
import com.cowave.hub.admin.domain.notice.biz.NoticeTypeBiz;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeChannel;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTypeChannel;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeChannelPolicyUpdate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeChannelSave;
import com.cowave.hub.admin.domain.notice.entity.pto.NoticeMsgPto;
import com.cowave.hub.admin.domain.notice.entity.query.NoticeMsgQuery;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.repository.facade.NoticeChannelRepositoryFacade;
import com.cowave.hub.admin.domain.notice.repository.facade.NoticeRepositoryFacade;
import com.cowave.hub.admin.domain.notice.repository.facade.NoticeTypeRepositoryFacade;
import com.cowave.hub.admin.service.notice.NoticeChannelService;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.tools.Collections;
import com.cowave.hub.admin.domain.notice.entity.vo.NoticeMessageExportVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class NoticeChannelServiceImpl implements NoticeChannelService {
    private final NoticeChannelRepositoryFacade channelRepositoryFacade;
    private final NoticeChannelBiz channelBiz;
    private final NoticeTypeRepositoryFacade typeRepositoryFacade;
    private final NoticeTypeBiz typeBiz;
    private final NoticeRepositoryFacade noticeRepositoryFacade;

    @Override
    public List<SysNoticeChannel> list(Long typeId) {
        return channelRepositoryFacade.queryList(Access.tenantId(), typeId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(NoticeChannelSave channelSave) {
        SysNoticeChannel channel = channelSave.newChannel();
        channel.setTenantId(Access.tenantId());
        channel.setUpdateBy(Access.userAccount());
        channel.setUpdateTime(Access.accessTime());
        channelBiz.update(channel);
    }

    @Override
    public SysNoticeTypeChannel getPolicy(Long typeId, NoticeChannelType channelType) {
        return typeRepositoryFacade.queryPolicy(Access.tenantId(), typeId, channelType);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updatePolicy(NoticeChannelPolicyUpdate policyUpdate) {
        SysNoticeTypeChannel channel = policyUpdate.newTypeChannel();
        channel.setTenantId(Access.tenantId());
        channel.setUpdateBy(Access.userAccount());
        channel.setUpdateTime(Access.accessTime());
        typeBiz.updatePolicy(channel);
    }

    @Override
    public Page<NoticeMsgPto> messageList(Long typeId, NoticeChannelType channelType, long pageIndex, long pageSize) {
        NoticeMsgQuery query = new NoticeMsgQuery();
        query.setTypeId(typeId);
        query.setChannelType(channelType);
        return noticeRepositoryFacade.queryMsgList(List.of(Access.<Integer>tenantId()), null, query, pageIndex, pageSize);
    }

    @Override
    public List<NoticeMessageExportVo> messageExport(Long typeId, NoticeChannelType channelType) {
        NoticeMsgQuery query = new NoticeMsgQuery();
        query.setTypeId(typeId);
        query.setChannelType(channelType);
        // 负数页大小关闭分页，导出当前类型和渠道的全部记录。
        List<NoticeMsgPto> messages = noticeRepositoryFacade.queryMsgList(
                List.of(Access.<Integer>tenantId()), null, query, 1, -1).getRecords();
        return Collections.copyToList(messages, NoticeMessageExportVo::fromMessage);
    }
}
