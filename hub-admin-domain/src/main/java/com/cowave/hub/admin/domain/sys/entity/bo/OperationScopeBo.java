package com.cowave.hub.admin.domain.sys.entity.bo;

import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class OperationScopeBo {

    /**
     * 当前租户id
     */
    private Integer tenantId;

    /**
     * 个人账号
     */
    private String userAccount;

    /**
     * 部门id
     */
    private Integer deptId;

    /**
     * 授权范围无法解析时禁止访问
     */
    private boolean denied;
}
