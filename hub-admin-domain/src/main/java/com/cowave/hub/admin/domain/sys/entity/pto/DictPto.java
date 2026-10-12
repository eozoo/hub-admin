package com.cowave.hub.admin.domain.sys.entity.pto;

import com.cowave.hub.admin.domain.sys.entity.SysDict;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class DictPto extends SysDict {

    /**
     * 类型名称
     */
    private String typeName;

    /**
     * 所属模块
     */
    private String moduleCode;

    /**
     * 模块名称
     */
    private String moduleName;
}
