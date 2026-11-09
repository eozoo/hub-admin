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
import com.cowave.hub.admin.domain.notice.entity.SysNotice;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeMsg;
import com.cowave.hub.flow.rpc.proto.entity.notice.FlowNotice;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeCommentSwitch;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeCreate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeUpdate;
import com.cowave.hub.admin.domain.notice.entity.query.NoticeQuery;
import com.cowave.hub.admin.domain.notice.entity.vo.NoticeVo;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface NoticeService {

    /**
     * 列表
     */
    Page<SysNotice> list(NoticeQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    NoticeVo info(Long id);

    /**
     * 新增
     */
    Long add(NoticeCreate noticeCreate);

    /**
     * 删除
     */
    void delete(List<Long> ids);

    /**
     * 修改
     */
    void update(NoticeUpdate noticeUpdate);

    /**
     * 发布
     */
    void publish(Long id);

    /**
     * 已读情况
     */
    Page<SysNoticeMsg> readers(Long noticeId, long pageIndex, long pageSize);

    /**
     * 互动开关
     */
    void updateInteraction(NoticeCommentSwitch commentSwitch);

    /**
     * 接收流程催办
     */
    void receiveFlowReminder(FlowNotice reminder);
}
