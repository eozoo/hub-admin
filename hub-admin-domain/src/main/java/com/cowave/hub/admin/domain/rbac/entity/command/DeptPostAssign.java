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
package com.cowave.hub.admin.domain.rbac.entity.command;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class DeptPostAssign {

    /**
     * 部门id
     */
    @NotNull(message = "{admin.dept.id.null}")
    @Positive
    private Integer deptId;

    /**
     * 岗位id列表
     */
    @NotEmpty(message = "{admin.post.id.null}")
    private Set<@NotNull(message = "{admin.post.id.null}") @Positive Integer> postIds;

    /**
     * 默认岗位id，空值不调整已有默认岗位
     */
    private Integer defaultPostId;

}
