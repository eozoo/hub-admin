package com.cowave.hub.admin.domain.sys.entity.query;

import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AlarmTypeQuery {

    /**
     * 类型名称
     */
    private String typeName;

    /**
     * 类型编码
     */
    private String typeCode;

    /**
     * 启用状态
     */
    private EnableStatus status;

}

