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
/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */
package com.cowave.hub.admin.domain.rbac.entity.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 操作权限及数据范围
 *
 * @author shanhuiming
 */
@Getter
@Setter
public class PermitScopeDto {

    /**
     * 操作权限编码
     */
    private String permit;

    /**
     * 数据范围 ID
     */
    private Integer scopeId;
}
