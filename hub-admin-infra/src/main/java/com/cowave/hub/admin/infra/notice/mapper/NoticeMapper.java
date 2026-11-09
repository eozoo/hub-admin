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
package com.cowave.hub.admin.infra.notice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cowave.hub.admin.domain.notice.entity.SysNotice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;

/**
 * @author shanhuiming
 */
@Mapper
public interface NoticeMapper extends BaseMapper<SysNotice> {

    /**
     * 消息是否可见
     */
    @Select("""
            <script>
            SELECT EXISTS (
                SELECT 1 FROM sys_notice n
                WHERE n.notice_id = #{noticeId} AND n.is_deleted = 0 AND n.channel_type = #{channelType}
                  AND (
                    -- 当前租户的管理范围包含草稿；已发布消息不限制类型。
                    (n.tenant_id = #{tenantId} AND (n.type_id = #{managedTypeId} OR n.notice_status = 3)
                      <if test="!adminUser">AND n.sender_id = #{userId}</if>)
                    OR
                    -- 接收人只能查看已发布消息，同时接收系统租户的跨租户消息。
                    (n.notice_status = 3 AND n.tenant_id IN (#{tenantId}, 1)
                      AND EXISTS (SELECT 1 FROM sys_notice_msg m
                                  WHERE m.tenant_id = n.tenant_id AND m.notice_id = n.notice_id
                                    AND m.user_id = #{userId} AND m.delete_status = 0))
                  )
            )
            </script>
            """)
    boolean queryVisible(Integer tenantId, Integer userId, boolean adminUser, Long noticeId,
                         Long managedTypeId, NoticeChannelType channelType);

    /**
     * 按事件标识保存消息
     */
    @Insert("""
            insert into sys_notice (
                tenant_id, event_id, event_type, channel_type, title, content, content_format, notice_status, comment_enabled,
                sender_id, sender_name, publish_time, receiver_count, create_by, create_time, update_by, update_time
            ) values (
                #{tenantId}, #{eventId}, #{eventType}, #{channelType.val}, #{title}, #{content}, #{contentFormat.val},
                #{noticeStatus.val}, #{commentEnabled.val}, #{senderId}, #{senderName}, #{publishTime}, #{receiverCount},
                #{createBy}, #{createTime}, #{updateBy}, #{updateTime}
            )
            on conflict (event_id) do nothing
            """)
    @Options(useGeneratedKeys = true, keyProperty = "noticeId", keyColumn = "notice_id")
    int saveByEventId(SysNotice notice);
}
