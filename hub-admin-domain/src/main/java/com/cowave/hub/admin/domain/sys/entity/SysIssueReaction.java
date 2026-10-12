package com.cowave.hub.admin.domain.sys.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.cowave.hub.admin.domain.sys.enums.IssueReactionTarget;
import com.cowave.hub.admin.domain.sys.enums.IssueReactionType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 问题与评论评价
 *
 * @author shanhuiming
 */
@Getter
@Setter
public class SysIssueReaction {

    /**
     * 评价id
     */
    @TableId(type = IdType.AUTO)
    private Long reactionId;

    /**
     * 问题id
     */
    private Long issueId;

    /**
     * 评价目标类型
     */
    private IssueReactionTarget targetType;

    /**
     * 问题或评论id
     */
    private Long targetId;

    /**
     * 评价用户id
     */
    private Integer userId;

    /**
     * 评价类型
     */
    private IssueReactionType reactionType;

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
