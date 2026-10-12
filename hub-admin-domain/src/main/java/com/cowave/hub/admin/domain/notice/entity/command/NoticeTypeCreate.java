package com.cowave.hub.admin.domain.notice.entity.command;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeTypeCreate {

    /**
     * 类型编码
     */
    @NotBlank(message = "{admin.notice.type.code.null}")
    private String typeCode;

    /**
     * 类型名称
     */
    @NotBlank(message = "{admin.notice.type.name.null}")
    private String typeName;

    /**
     * 启用状态
     */
    @NotNull(message = "{admin.notice.status.null}")
    private EnableStatus status;

    public SysNoticeType newType() {
        SysNoticeType type = new SysNoticeType();
        type.setTypeCode(typeCode.trim());
        type.setTypeName(typeName.trim());
        type.setStatus(status);
        return type;
    }
}
