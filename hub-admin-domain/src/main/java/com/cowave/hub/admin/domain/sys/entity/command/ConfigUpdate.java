package com.cowave.hub.admin.domain.sys.entity.command;

import com.cowave.hub.admin.domain.sys.entity.SysConfig;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class ConfigUpdate extends ConfigCreate {

    /**
     * 配置id
     */
    @NotNull(message = "{admin.config.id.null}")
    @Positive
    private Integer configId;

    @Override
    public SysConfig newConfig() {
        SysConfig config = super.newConfig();
        config.setConfigId(configId);
        return config;
    }
}
