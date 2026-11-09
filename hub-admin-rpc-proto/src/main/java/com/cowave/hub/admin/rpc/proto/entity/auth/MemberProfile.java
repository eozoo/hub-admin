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
package com.cowave.hub.admin.rpc.proto.entity.auth;

import lombok.Data;

/**
 * @author shanhuiming
 */
@Data
public class MemberProfile {

    /**
     * 成员id
     */
    private Integer memberId;

    /**
     * 成员名称
     */
    private String memberName;

    /**
     * 成员账号
     */
    private String memberAccount;

    /**
     * 成员邮箱
     */
    private String memberEmail;

    /**
     * 成员头像地址
     */
    private String memberAvatar;

    /**
     * 成员个性签名
     */
    private String memberSign;
}
