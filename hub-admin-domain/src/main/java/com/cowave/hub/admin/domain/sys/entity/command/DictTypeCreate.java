package com.cowave.hub.admin.domain.sys.entity.command;

import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import com.cowave.hub.admin.domain.sys.entity.SysDictType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class DictTypeCreate {

    /**
     * 所属模块
     */
    @NotBlank(message = "{admin.dict.type.module.null}")
    @Size(max = 100)
    private String moduleCode;

    /**
     * 类型编码
     */
    @NotBlank(message = "{admin.dict.type.code.null}")
    @Size(max = 100)
    private String typeCode;

    /**
     * 类型名称
     */
    @NotBlank(message = "{admin.dict.type.name.null}")
    @Size(max = 100)
    private String typeName;

    /**
     * 状态
     */
    @NotNull(message = "{admin.dict.type.status.null}")
    private EnableStatus status = EnableStatus.ENABLE;

    /**
     * 是否模板
     */
    @NotNull(message = "{admin.dict.type.template.null}")
    @Min(0)
    @Max(1)
    private Integer isTemplate = 0;

    /**
     * 备注
     */
    @Size(max = 200)
    private String remark;

    public SysDictType newType() {
        SysDictType type = new SysDictType();
        type.setModuleCode(moduleCode.trim());
        type.setTypeCode(typeCode.trim());
        type.setTypeName(typeName.trim());
        type.setStatus(status);
        type.setIsTemplate(isTemplate);
        type.setRemark(remark);
        return type;
    }
}
