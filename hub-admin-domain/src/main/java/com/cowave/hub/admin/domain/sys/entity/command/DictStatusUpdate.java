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
public class DictStatusUpdate {

    /**
     * ID
     */
    @NotNull(message = "{admin.dict.id.null}")
    @Positive
    private Long dictId;

    /**
     * 状态
     */
    @NotNull(message = "{admin.dict.status.null}")
    private EnableStatus status;
}
