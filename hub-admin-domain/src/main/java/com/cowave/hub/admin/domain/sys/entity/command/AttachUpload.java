package com.cowave.hub.admin.domain.sys.entity.command;

import com.cowave.hub.admin.domain.sys.enums.AttachType;
import com.cowave.hub.admin.domain.sys.entity.SysAttachOwner;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AttachUpload {

    /**
     * 宿主ID
     */
    @Size(max = 64)
    private String ownerId;

    /**
     * 宿主模块
     */
    @NotBlank(message = "{admin.attach.module.null}")
    @Size(max = 100)
    private String ownerModule;

    /**
     * 附件类型
     */
    @NotNull(message = "{admin.attach.type.null}")
    private AttachType attachType;

    /**
     * 是否私有，0 否，1 是
     */
    @NotNull(message = "{admin.attach.private.null}")
    @Min(0)
    @Max(1)
    private Integer isPrivate = 1;

    /**
     * 转换附件关联信息
     */
    public SysAttachOwner newOwner() {
        SysAttachOwner attach = new SysAttachOwner();
        attach.setOwnerId(StringUtils.isBlank(ownerId) ? null : ownerId);
        attach.setOwnerModule(ownerModule);
        attach.setAttachType(attachType);
        attach.setIsPrivate(isPrivate);
        return attach;
    }
}
