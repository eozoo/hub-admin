package com.cowave.hub.admin.domain.sys.entity.command;

import com.cowave.hub.admin.domain.sys.entity.SysDict;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class DictUpdate extends DictCreate {

    /**
     * 字典ID
     */
    @NotNull(message = "{admin.dict.id.null}")
    @Positive
    private Long dictId;

    @Override
    public SysDict newDict() {
        SysDict dict = super.newDict();
        dict.setDictId(dictId);
        return dict;
    }
}
