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
package com.cowave.hub.admin.domain.sys.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.cowave.hub.admin.domain.sys.enums.IssueCommentType;
import com.cowave.hub.admin.domain.sys.enums.IssueStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 问题评论
 *
 * @author shanhuiming
 */
@Getter
@Setter
public class SysIssueComment {

    /**
     * 评论id
     */
    @TableId(type = IdType.AUTO)
    private Long commentId;

    /**
     * 问题id
     */
    private Long issueId;

    /**
     * 记录类型
     */
    private IssueCommentType commentType;

    /**
     * 回复的评论id，顶级记录为0
     */
    private Long parentId;

    /**
     * 根评论id，顶级记录为0
     */
    private Long rootId;

    /**
     * 被回复用户id
     */
    private Integer replyUserId;

    /**
     * 评论人id
     */
    private Integer userId;

    /**
     * 评论正文
     */
    private String content;

    /**
     * 变更前状态
     */
    private IssueStatus beforeStatus;

    /**
     * 变更后状态
     */
    private IssueStatus afterStatus;

    /**
     * 好评数
     */
    private Integer likeCount;

    /**
     * 差评数
     */
    private Integer dislikeCount;

    /**
     * 是否删除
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
