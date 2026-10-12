/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.cowave.hub.admin.domain.rbac2.entity.pto;

import com.cowave.hub.admin.domain.rbac2.enums.AccountType;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class TenantAccessPto {

    /**
     * 当前租户 ID
     */
    private Integer tenantId;

    /**
     * 当前租户编码
     */
    private String tenantCode;

    /**
     * 账号类型
     */
    private AccountType userType;

    /**
     * 租户内用户编码
     */
    private String userCode;

    /**
     * 用户名称
     */
    private String userName;

    /**
     * 主部门 ID
     */
    private Integer deptId;

    /**
     * 主部门编码
     */
    private String deptCode;

    /**
     * 主部门名称
     */
    private String deptName;
}
