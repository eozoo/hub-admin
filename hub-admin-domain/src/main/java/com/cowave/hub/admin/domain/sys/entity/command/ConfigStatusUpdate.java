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
public class ConfigStatusUpdate {

    /**
     * 配置id
     */
    @NotNull(message = "{admin.config.id.null}")
    @Positive
    private Integer configId;

    /**
     * 启停状态
     */
    @NotNull(message = "{admin.config.status.null}")
    private EnableStatus status;
}
