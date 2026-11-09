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
package com.cowave.hub.admin.domain.notice.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.cowave.hub.admin.domain.notice.entity.bo.NoticeTargetScope;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.enums.NoticeContentFormat;
import com.cowave.hub.flow.rpc.proto.enums.FlowNoticeEventType;
import com.cowave.hub.admin.domain.notice.enums.NoticePriority;
import com.cowave.hub.admin.domain.notice.enums.NoticeStatus;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.zoo.framework.support.mybatis.handler.JsonObjectHandler;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.cowave.hub.admin.domain.notice.enums.SmsProvider;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;
import java.util.Date;

/**
 * 消息内容
 *
 * @author shanhuiming
 */
@Getter
@Setter
@TableName(autoResultMap = true)
public class SysNotice {

    /**
     * 消息id
     */
    @TableId(type = IdType.AUTO)
    private Long noticeId;

    /**
     * 来源事件标识，用于重复投递去重
     */
    private String eventId;

    /**
     * 来源事件类型
     */
    private FlowNoticeEventType eventType;

    /**
     * 租户id
     */
    private Integer tenantId;

    /**
     * 类型id（0表示用户自定义消息）
     */
    private Long typeId;

    /**
     * 渠道类型
     */
    private NoticeChannelType channelType;

    /**
     * 模板id
     */
    private Long templateId;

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
    @TableField(typeHandler = JsonObjectHandler.class)
    private Map<String, Object> contentParams;

    /**
     * 短信服务商
     */
    private SmsProvider smsProvider;

    /**
     * 短信云平台模板id
     */
    private String smsTemplateId;

    /**
     * 内容格式
     */
    private NoticeContentFormat contentFormat;

    /**
     * 优先级
     */
    private NoticePriority noticePriority;

    /**
     * 发送目标
     */
    @TableField(typeHandler = JsonObjectHandler.class)
    private NoticeTargetScope targetScope;

    /**
     * 发送人id
     */
    private Integer senderId;

    /**
     * 发送人名称
     */
    private String senderName;

    /**
     * 消息状态
     */
    private NoticeStatus noticeStatus;

    /**
     * 展开去重后的实际接收人数
     */
    private Integer receiverCount;

    /**
     * 已读人数统计
     */
    private Integer readCount;

    /**
     * 允许评论和点赞
     */
    private EnableStatus commentEnabled;

    /**
     * 评论数统计
     */
    private Integer commentCount;

    /**
     * 点赞数统计
     */
    private Integer likeCount;

    /**
     * 差评数统计
     */
    private Integer dislikeCount;

    /**
     * 计划发布时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date scheduleTime;

    /**
     * 有效期截止时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date expireTime;

    /**
     * 实际发布时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date publishTime;

    /**
     * 撤回时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date revokeTime;

    /**
     * 是否删除(0否 1是)
     */
    private Integer isDeleted;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private String createBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private Date createTime;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
