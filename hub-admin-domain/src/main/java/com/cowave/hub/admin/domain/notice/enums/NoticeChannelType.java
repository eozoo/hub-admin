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
package com.cowave.hub.admin.domain.notice.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.cowave.zoo.tools.EnumVal;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * @author shanhuiming
 */
@Getter
@RequiredArgsConstructor
public enum NoticeChannelType implements EnumVal<String> {

    /**
     * 系统
     */
    SYSTEM("system", "系统"),

    /**
     * 邮箱
     */
    EMAIL("email", "邮箱"),

    /**
     * 钉钉
     */
    DINGTALK("dingtalk", "钉钉"),

    /**
     * 企业微信
     */
    WECHAT("wechat", "企业微信"),

    /**
     * 短信
     */
    SMS("sms", "短信");

    @EnumValue
    @JsonValue
    private final String val;

    private final String desc;

    public boolean supportFormat(NoticeContentFormat format) {
        return switch (this) {
            case SYSTEM -> format == NoticeContentFormat.TEXT || format == NoticeContentFormat.RICH_TEXT;
            case EMAIL -> format == NoticeContentFormat.TEXT || format == NoticeContentFormat.HTML
                    || format == NoticeContentFormat.RICH_TEXT;
            case DINGTALK, WECHAT -> format == NoticeContentFormat.TEXT || format == NoticeContentFormat.MARKDOWN
                    || format == NoticeContentFormat.CARD;
            case SMS -> format == NoticeContentFormat.TEXT;
        };
    }

}
