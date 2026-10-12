package com.cowave.hub.admin.domain.sys.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.cowave.hub.admin.domain.sys.enums.AttachType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 附件宿主关联
 *
 * @author shanhuiming
 */
@Getter
@Setter
public class SysAttachOwner {

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 访问标识
     */
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private String accessKey;

    /**
     * 附件id
     */
    private Long attachId;

    /**
     * 租户id
     */
    private Integer tenantId;

    /**
     * 宿主模块
     */
    private String ownerModule;

    /**
     * 宿主id
     */
    private String ownerId;

    /**
     * 附件类型
     */
    private AttachType attachType;

    /**
     * 附件名称
     */
    private String attachName;

    /**
     * 是否私有 0否 1是
     */
    private Integer isPrivate;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 是否删除
     */
    @TableLogic
    private Integer isDeleted;

    /**
     * 关联过期时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date expireTime;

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
