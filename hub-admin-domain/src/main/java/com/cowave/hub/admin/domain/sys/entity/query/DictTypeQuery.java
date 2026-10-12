package com.cowave.hub.admin.domain.sys.entity.query;

import com.cowave.hub.admin.domain.rbac2.enums.EnableStatus;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class DictTypeQuery {

    /**
     * 所属模块
     */
    private String moduleCode;

    /**
     * 类型编码或名称
     */
    private String keyword;

    /**
     * 状态
     */
    private EnableStatus status;
}
