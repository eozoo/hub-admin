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
package com.cowave.hub.admin.domain.notice.entity.bo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeTargetScope {

    /**
     * 全部有效租户成员
     */
    private boolean all;

    /**
     * 指定用户id
     */
    @NotNull(message = "{admin.notice.targets.null}")
    private List<@NotNull @Positive Integer> userIds = List.of();

    /**
     * 指定部门id
     */
    @NotNull(message = "{admin.notice.targets.null}")
    private List<@NotNull @Positive Integer> deptIds = List.of();

    /**
     * 指定角色id
     */
    @NotNull(message = "{admin.notice.targets.null}")
    private List<@NotNull @Positive Integer> roleIds = List.of();

    /**
     * 指定范围是否为空
     */
    @JsonIgnore
    public boolean isEmpty() {
        return !all && userIds.isEmpty() && deptIds.isEmpty() && roleIds.isEmpty();
    }
}
