/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.cowave.hub.admin.domain.rbac2.entity.pto;

import com.cowave.hub.admin.domain.rbac2.entity.SysScope;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class ApiMenuScopePto extends SysScope {

    /**
     * 菜单 ID
     */
    @JsonIgnore
    private Integer menuId;
}
