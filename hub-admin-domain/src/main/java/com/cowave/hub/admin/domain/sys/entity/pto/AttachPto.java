package com.cowave.hub.admin.domain.sys.entity.pto;

import com.cowave.hub.admin.domain.sys.entity.SysAttach;
import com.cowave.hub.admin.domain.sys.enums.AttachType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AttachPto extends SysAttach {

    /**
     * 附件关联id
     */
    private Long id;

    /**
     * 访问标识
     */
    private String accessKey;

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
    private Integer isDeleted;

    /**
     * 关联过期时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date expireTime;
}
