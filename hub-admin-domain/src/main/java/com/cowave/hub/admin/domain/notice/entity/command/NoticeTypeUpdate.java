package com.cowave.hub.admin.domain.notice.entity.command;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeTypeUpdate extends NoticeTypeCreate {

    /**
     * 类型ID
     */
    @NotNull(message = "{admin.notice.type.id.null}")
    private Long typeId;

    @Override
    public SysNoticeType newType() {
        SysNoticeType type = super.newType();
        type.setTypeId(typeId);
        return type;
    }
}
