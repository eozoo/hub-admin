package com.cowave.hub.admin.domain.sys.entity.command;

import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class DictTypeStatusUpdate {

    /**
     * 类型ID
     */
    @NotNull(message = "{admin.dict.type.id.null}")
    @Positive
    private Integer typeId;

    /**
     * 状态
     */
    @NotNull(message = "{admin.dict.type.status.null}")
    private EnableStatus status;
}
