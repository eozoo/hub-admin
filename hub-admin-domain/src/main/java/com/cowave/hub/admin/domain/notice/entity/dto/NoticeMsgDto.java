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
package com.cowave.hub.admin.domain.notice.entity.dto;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeMsg;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.enums.NoticeContentFormat;
import com.cowave.hub.admin.domain.notice.enums.NoticePriority;
import com.cowave.hub.admin.domain.notice.enums.NoticeStatus;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.cowave.hub.admin.domain.notice.enums.SmsProvider;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;
import java.util.Date;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeMsgDto extends SysNoticeMsg {

    /**
     * 类型id
     */
    private Long typeId;

    /**
     * 渠道类型
     */
    private NoticeChannelType channelType;

    /**
     * 消息标题
     */
    private String title;

    /**
     * 内容快照
     */
    private String content;

    /**
     * 卡片按钮文字
     */
    private String buttonText;

    /**
     * 卡片跳转地址
     */
    private String buttonUrl;

    /**
     * 参数快照，比如短信模板参数
     */
    private Map<String, Object> contentParams;

    /**
     * 短信服务商
     */
    private SmsProvider smsProvider;

    /**
     * 云平台短信模板id
     */
    private String smsTemplateId;

    /**
     * 内容格式
     */
    private NoticeContentFormat contentFormat;

    /**
     * 模板id
     */
    private Long templateId;

    /**
     * 模板编码，短信使用云平台模板编码
     */
    private String templateCode;

    /**
     * 消息优先级
     */
    private NoticePriority noticePriority;

    /**
     * 消息状态
     */
    private NoticeStatus noticeStatus;

    /**
     * 发送人id
     */
    private Integer senderId;

    /**
     * 发送人名称
     */
    private String senderName;

    /**
     * 评论点赞开关
     */
    private EnableStatus commentEnabled;

    /**
     * 计划发布时间，空值表示未设置定时发布
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date scheduleTime;

    /**
     * 消息有效期截止时间，空值表示长期有效
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date expireTime;

    /**
     * 发布时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date publishTime;
}
