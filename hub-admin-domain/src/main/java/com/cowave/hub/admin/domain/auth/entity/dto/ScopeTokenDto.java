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
package com.cowave.hub.admin.domain.auth.entity.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class ScopeTokenDto {

    /**
     * 令牌id
     */
    private Integer tokenId;

    /**
     * 令牌名称
     */
    private String tokenName;

    /**
     * 所属用户名称
     */
    private String userName;

    /**
     * 权限标识
     */
    private String permit;

    /**
     * 权限配置是否已变更
     */
    private Integer permissionChanged;
}
