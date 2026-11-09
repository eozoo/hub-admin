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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeMsg;
import com.cowave.hub.admin.domain.notice.entity.dto.NoticeMsgDto;
import com.cowave.hub.admin.domain.notice.entity.query.NoticeMsgQuery;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import com.cowave.zoo.framework.support.mybatis.handler.JsonObjectHandler;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface NoticeMsgMapper extends BaseMapper<SysNoticeMsg> {

    /**
     * 未读消息计数
     */
    @Select("""
            <script>
            SELECT COUNT(*) FROM sys_notice_msg r
            JOIN sys_notice n ON n.tenant_id = r.tenant_id AND n.notice_id = r.notice_id
            WHERE r.tenant_id IN
              <foreach collection="tenantIds" item="tenantId" open="(" separator="," close=")">#{tenantId}</foreach>
              AND r.user_id = #{userId}
              AND r.read_status = 0 AND r.delete_status = 0
              <if test="channelType != null">AND n.channel_type = #{channelType}</if>
              AND n.is_deleted = 0 AND n.notice_status = 3
            </script>
            """)
    long countUnread(@Param("tenantIds") List<Integer> tenantIds, @Param("userId") Integer userId,
                     @Param("channelType") NoticeChannelType channelType);

    /**
     * 保存接收人
     */
    @Insert("""
            <script>
            INSERT INTO sys_notice_msg(tenant_id, notice_id, user_id, user_name, read_status,
                delete_status, create_time, update_time)
            VALUES
            <foreach collection="receivers" item="receiver" separator=",">
              (#{receiver.tenantId}, #{receiver.noticeId},
               #{receiver.userId}, #{receiver.userName}, #{receiver.readStatus}, 0,
               #{receiver.createTime}, #{receiver.updateTime})
            </foreach>
            </script>
            """)
    void insertMsgs(@Param("receivers") List<SysNoticeMsg> receivers);

    /**
     * 消息列表
     */
    @Select("""
            <script>
            SELECT r.*, n.type_id, n.channel_type, n.template_id, n.title, n.content, n.button_text, n.button_url, 
                   n.content_params, n.sms_provider, n.sms_template_id, n.content_format,
                   n.notice_priority, n.notice_status, n.sender_id, n.sender_name,
                   n.comment_enabled, n.schedule_time, n.expire_time, n.publish_time,
                   CASE WHEN n.channel_type = 'sms' THEN n.sms_template_id ELSE t.template_code END AS template_code
            FROM sys_notice_msg r
            JOIN sys_notice n ON n.tenant_id = r.tenant_id AND n.notice_id = r.notice_id
            LEFT JOIN sys_notice_template t ON t.tenant_id = n.tenant_id AND t.template_id = n.template_id
            WHERE r.tenant_id IN
              <foreach collection="tenantIds" item="tenantId" open="(" separator="," close=")">#{tenantId}</foreach>
            <if test="userId != null">AND r.user_id = #{userId}</if>
            <if test="query.typeId != null">AND n.type_id = #{query.typeId}</if>
            <if test="query.channelType != null">AND n.channel_type = #{query.channelType}</if>
            <if test="query.noticeStatus != null">AND n.notice_status = #{query.noticeStatus}</if>
            <if test="query.noticeDeleted != null">AND n.is_deleted = #{query.noticeDeleted}</if>
            <if test="query.deleteStatus != null">AND r.delete_status = #{query.deleteStatus}</if>
            <if test="query.keyword != null and query.keyword != ''">AND n.title ILIKE CONCAT('%', #{query.keyword}, '%')</if>
            <if test="query.readStatus != null">AND r.read_status = #{query.readStatus}</if>
            ORDER BY r.create_time DESC, r.msg_id DESC
            </script>
            """)
    @Results({
            @Result(column = "content_params", property = "contentParams", typeHandler = JsonObjectHandler.class)
    })
    Page<NoticeMsgDto> queryMsgList(Page<NoticeMsgDto> page, List<Integer> tenantIds, Integer userId, NoticeMsgQuery query);
}
