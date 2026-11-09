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

import com.cowave.hub.admin.domain.rbac.entity.SysTenantUser;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class UserUpdate {

    /**
     * 用户id
     */
    @NotNull(message = "{admin.user.id.null}")
    @Positive
    private Integer userId;

    /**
     * 租户内职级
     */
    @Size(max = 64)
    private String userRank;

    /**
     * 成员备注
     */
    @Size(max = 200)
    private String remark;

    /**
     * 直属汇报对象id列表，空集合表示无汇报对象
     */
    @NotNull(message = "{admin.user.parents.null}")
    private Set<@NotNull(message = "{admin.user.id.null}") @Positive Integer> parentIds;

    public SysTenantUser newMember() {
        SysTenantUser member = new SysTenantUser();
        member.setUserId(userId);
        member.setUserRank(userRank);
        member.setRemark(remark);
        return member;
    }
}
