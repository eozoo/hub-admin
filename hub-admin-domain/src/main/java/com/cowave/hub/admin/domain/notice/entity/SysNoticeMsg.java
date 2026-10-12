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
import com.cowave.hub.admin.domain.notice.enums.NoticeReadStatus;
import com.cowave.hub.admin.domain.notice.enums.NoticeRecordMode;
import com.cowave.hub.admin.domain.notice.enums.NoticeRetryPolicy;
import com.cowave.hub.admin.domain.notice.enums.NoticeRetryStatus;
import com.cowave.hub.admin.domain.notice.enums.NoticeSendStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.cowave.hub.admin.domain.notice.enums.NoticeRecipientType;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 消息接收与发送记录
 *
 * @author shanhuiming
 */
@Getter
@Setter
@TableName(autoResultMap = true)
public class SysNoticeMsg {

    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long msgId;

    /**
     * 租户id
     */
    private Integer tenantId;

    /**
     * 消息id
     */
    private Long noticeId;

    /**
     * 接收目标，如邮箱、手机号或群标识
     */
    private String recipient;

    /**
     * 接收目标类型
     */
    private NoticeRecipientType recipientType;


    /**
     * 接收用户id
     */
    private Integer userId;

    /**
     * 接收用户名称
     */
    private String userName;

    /**
     * 阅读状态
     */
    private NoticeReadStatus readStatus;

    /**
     * 阅读时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date readTime;

    /**
     * 用户侧删除状态(0未删除 1已删除)
     */
    private Integer deleteStatus;

    /**
     * 用户侧删除时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date deleteTime;

    /**
     * 发送状态
     */
    private NoticeSendStatus status;

    /**
     * 重试状态
     */
    private NoticeRetryStatus retryStatus;

    /**
     * 记录策略快照
     */
    private NoticeRecordMode recordMode;

    /**
     * 首次重试间隔（秒）
     */
    private Integer retryInterval;

    /**
     * 重试策略快照
     */
    private NoticeRetryPolicy retryPolicy;

    /**
     * 已重试次数
     */
    private Integer retryCount;

    /**
     * 最大重试次数快照
     */
    private Integer maxRetries;

    /**
     * 下次重试时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date nextRetryTime;

    /**
     * 最近尝试时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date lastAttemptTime;

    /**
     * 失败错误码
     */
    private String errorCode;

    /**
     * 失败原因
     */
    private String errorMessage;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
