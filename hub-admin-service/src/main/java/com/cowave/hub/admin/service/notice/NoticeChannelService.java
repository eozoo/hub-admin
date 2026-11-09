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
package com.cowave.hub.admin.service.notice;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeChannel;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTypeChannel;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeChannelPolicyUpdate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeChannelSave;
import com.cowave.hub.admin.domain.notice.entity.dto.NoticeMsgDto;
import com.cowave.hub.admin.domain.notice.entity.vo.NoticeMessageExportVo;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface NoticeChannelService {

    /**
     * 渠道配置列表
     */
    List<SysNoticeChannel> list(Long typeId);

    /**
     * 修改渠道配置
     */
    void update(NoticeChannelSave channelSave);

    /**
     * 获取渠道策略
     */
    SysNoticeTypeChannel getPolicy(Long typeId, NoticeChannelType channelType);

    /**
     * 修改渠道策略
     */
    void updatePolicy(NoticeChannelPolicyUpdate policyUpdate);

    /**
     * 渠道消息记录
     */
    Page<NoticeMsgDto> messageList(Long typeId, NoticeChannelType channelType, long pageIndex, long pageSize);

    /**
     * 导出渠道消息记录
     */
    List<NoticeMessageExportVo> messageExport(Long typeId, NoticeChannelType channelType);
}
