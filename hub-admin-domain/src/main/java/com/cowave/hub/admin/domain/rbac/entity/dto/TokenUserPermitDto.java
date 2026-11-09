/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0.txt
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and limitations under the License.
 */
package com.cowave.hub.admin.domain.rbac.entity.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class TokenUserPermitDto {

    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 是否租户管理员
     */
    private boolean administrator;

    /**
     * 操作权限，管理员为通配权限
     */
    private String permit;

    /**
     * 数据范围id
     */
    private Integer scopeId;
    /**
     * 范围是否仍存在且适用于当前权限节点
     */
    private boolean scopeAvailable;
}
