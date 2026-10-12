package com.cowave.hub.admin.domain.sys.entity.command;

import com.cowave.hub.admin.domain.sys.entity.SysDictType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class DictTypeUpdate extends DictTypeCreate {

    /**
     * 类型ID
     */
    @NotNull(message = "{admin.dict.type.id.null}")
    @Positive
    private Integer typeId;

    @Override
    public SysDictType newType() {
        SysDictType type = super.newType();
        type.setTypeId(typeId);
        return type;
    }
}
