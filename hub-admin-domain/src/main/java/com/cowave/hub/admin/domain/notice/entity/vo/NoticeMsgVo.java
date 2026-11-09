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
package com.cowave.hub.admin.domain.notice.entity.vo;

import com.cowave.hub.admin.domain.notice.entity.SysNotice;
import com.cowave.hub.admin.domain.notice.enums.NoticeContentFormat;
import com.cowave.hub.admin.domain.notice.enums.NoticePriority;
import com.cowave.hub.admin.domain.notice.enums.NoticeStatus;
import com.cowave.hub.admin.domain.notice.enums.NoticeReactionType;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import java.util.Date;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeMsgVo {

    /**
     * 消息id
     */
    private Long noticeId;

    /**
     * 租户id
     */
    private Integer tenantId;

    /**
     * 消息标题
     */
    private String title;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 内容格式
     */
    private NoticeContentFormat contentFormat;

    /**
     * 优先级
     */
    private NoticePriority noticePriority;

    /**
     * 卡片按钮文字
     */
    private String buttonText;

    /**
     * 卡片跳转地址
     */
    private String buttonUrl;

    /**
     * 发布人id
     */
    private Integer senderId;

    /**
     * 发布人名称
     */
    private String senderName;

    /**
     * 消息状态
     */
    private NoticeStatus noticeStatus;

    /**
     * 评论与评价开关
     */
    private EnableStatus commentEnabled;

    /**
     * 评论数
     */
    private Integer commentCount;

    /**
     * 好评数
     */
    private Integer likeCount;

    /**
     * 差评数
     */
    private Integer dislikeCount;

    /**
     * 当前用户的评价
     */
    private NoticeReactionType reactionType;

    /**
     * 发布时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date publishTime;

    /**
     * 有效期截止时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date expireTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    public static NoticeMsgVo fromNotice(SysNotice notice) {
        NoticeMsgVo vo = new NoticeMsgVo();
        BeanUtils.copyProperties(notice, vo);
        return vo;
    }
}
