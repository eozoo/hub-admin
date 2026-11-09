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
package com.cowave.hub.admin.service.notice.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.notice.biz.NoticeChannelBiz;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeChannel;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTypeChannel;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeChannelPolicyUpdate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeChannelSave;
import com.cowave.hub.admin.domain.notice.entity.dto.NoticeMsgDto;
import com.cowave.hub.admin.domain.notice.entity.query.NoticeMsgQuery;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.repository.facade.NoticeChannelRepositoryFacade;
import com.cowave.hub.admin.domain.notice.repository.facade.NoticeRepositoryFacade;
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
        return channelRepositoryFacade.queryPolicy(Access.tenantId(), typeId, channelType);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updatePolicy(NoticeChannelPolicyUpdate policyUpdate) {
        SysNoticeTypeChannel channel = policyUpdate.newTypeChannel();
        channel.setTenantId(Access.tenantId());
        channel.setUpdateBy(Access.userAccount());
        channel.setUpdateTime(Access.accessTime());
        channelBiz.updatePolicy(channel);
    }

    @Override
    public Page<NoticeMsgDto> messageList(Long typeId, NoticeChannelType channelType, long pageIndex, long pageSize) {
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
        List<NoticeMsgDto> messages = noticeRepositoryFacade.queryMsgList(
                List.of(Access.<Integer>tenantId()), null, query, 1, -1).getRecords();
        return Collections.copyToList(messages, NoticeMessageExportVo::fromMessage);
    }
}
