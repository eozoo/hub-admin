package com.cowave.hub.admin.domain.sys.entity.pto;

import com.cowave.hub.admin.domain.sys.entity.SysDict;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DictCodePto {

    /**
     * 类型编码
     */
    private String typeCode;

    /**
     * 字典编码
     */
    private String dictCode;

    public static DictCodePto fromDict(SysDict dict) {
        return new DictCodePto(dict.getTypeCode(), dict.getDictCode());
    }
}
