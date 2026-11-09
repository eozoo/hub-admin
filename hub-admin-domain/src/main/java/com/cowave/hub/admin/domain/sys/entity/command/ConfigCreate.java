/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0.txt
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and limitations under the License.
 */
package com.cowave.hub.admin.domain.sys.entity.command;

import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.sys.entity.SysConfig;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class ConfigCreate {

    /**
     * 配置名称
     */
    @NotBlank(message = "{admin.config.name.null}")
    @Size(max = 100)
    private String configName;

    /**
     * 配置键
     */
    @NotBlank(message = "{admin.config.key.null}")
    @Size(max = 100)
    private String configKey;

    /**
     * 配置值
     */
    @NotBlank(message = "{admin.config.value.null}")
    private String configValue;

    /**
     * 值类型，未指定时按字符串处理
     */
    @Pattern(regexp = "string|int32|int64|bool|float|double|decimal|datetime|custom")
    private String valueType = "string";

    /**
     * 值转换器
     */
    @Size(max = 100)
    private String valueParser;

    /**
     * 是否系统默认配置
     */
    @NotNull(message = "{admin.config.default.null}")
    @Min(0)
    @Max(1)
    private Integer isDefault = 0;

    /**
     * 是否新租户模板，仅系统租户可设置
     */
    @NotNull(message = "{admin.config.template.null}")
    @Min(0)
    @Max(1)
    private Integer isTemplate = 0;

    /**
     * 状态
     */
    @NotNull(message = "{admin.config.status.null}")
    private EnableStatus status = EnableStatus.ENABLE;

    /**
     * 备注
     */
    @Size(max = 500)
    private String remark;

    public SysConfig newConfig() {
        SysConfig config = new SysConfig();
        config.setConfigName(configName);
        config.setConfigKey(configKey);
        config.setConfigValue(configValue);
        config.setValueType(StringUtils.defaultIfBlank(valueType, "string"));
        config.setValueParser(valueParser);
        config.setIsDefault(isDefault);
        config.setIsTemplate(isTemplate);
        config.setStatus(status);
        config.setRemark(remark);
        return config;
    }
}
