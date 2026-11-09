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
package com.cowave.hub.admin.rpc.proto.entity.rbac.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Set;

/**
 * 校验指定租户的有效成员
 *
 * @param tenantId 目标租户 ID
 * @param userAccounts 待校验的全局账号
 * @author shanhuiming
 */
public record MemberValidate(
        @NotNull(message = "{admin.tenant.id.null}")
        @Positive(message = "{admin.tenant.id.invalid}") Integer tenantId,
        @NotNull(message = "{admin.user.accounts.null}")
        Set<@NotBlank(message = "{admin.user.account.null}") String> userAccounts) {

}
