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
package com.cowave.hub.admin.domain.rbac.entity.query;

import com.cowave.hub.admin.domain.rbac.enums.AccountType;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AccountQuery {

    /**
     * 姓名或账号关键词
     */
    private String keyword;

    /**
     * 用户电话
     */
    private String userPhone;

    /**
     * 账号类型
     */
    private AccountType userType;

    /**
     * 账号状态
     */
    private EnableStatus userStatus;

}
