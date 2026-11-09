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
package com.cowave.hub.admin.domain.auth.enums;

import com.cowave.zoo.tools.EnumVal;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * @author shanhuiming
 */
@Getter
@RequiredArgsConstructor
public enum LoginSource implements EnumVal<String> {

    /**
     * 账号密码
     */
    PASSWORD("password"),

    /**
     * LDAP
     */
    LDAP("ldap"),

    /**
     * GitLab
     */
    GITLAB("gitlab"),

    /**
     * GitHub
     */
    GITHUB("github"),

    /**
     * 企业微信
     */
    WECHAT("wechat"),

    /**
     * 钉钉登录
     */
    DINGTALK("dingtalk"),

    /**
     * QQ
     */
    QQ("qq"),

    /**
     * 哔哩哔哩
     */
    BILIBILI("bilibili");

    @JsonValue
    private final String val;

    public static LoginSource of(String value) {
        for (LoginSource source : values()) {
            if (source.getVal().equals(value)) {
                return source;
            }
        }
        return null;
    }
}
