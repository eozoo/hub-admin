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
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.enums.NoticeRecordMode;
import com.cowave.hub.admin.domain.notice.enums.NoticeRetryPolicy;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 消息类型的渠道策略（记录&重试）
 *
 * @author shanhuiming
 */
@Getter
@Setter
public class SysNoticeTypeChannel {

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 租户ID
     */
    private Integer tenantId;

    /**
     * 类型ID
     */
    private Long typeId;

    /**
     * 渠道类型
     */
    private NoticeChannelType channelType;

    /**
     * 失败是否重试
     */
    private Boolean retryEnabled;

    /**
     * 记录策略
     */
    private NoticeRecordMode recordMode;

    /**
     * 最大重试次数
     */
    private Integer maxRetries;

    /**
     * 首次重试间隔（秒）
     */
    private Integer retryInterval;

    /**
     * 退避策略
     */
    private NoticeRetryPolicy retryPolicy;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private String createBy;

    /**
     * 创建时间
     */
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
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
