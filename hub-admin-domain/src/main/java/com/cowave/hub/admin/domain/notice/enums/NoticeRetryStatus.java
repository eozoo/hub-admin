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
public enum NoticeRetryStatus implements EnumVal<Integer> {

    /**
     * 无需重试
     */
    NONE(0, "无需重试"),

    /**
     * 待重试
     */
    PENDING(1, "待重试"),

    /**
     * 重试中
     */
    RETRYING(2, "重试中"),

    /**
     * 重试成功
     */
    SUCCESS(3, "重试成功"),

    /**
     * 已放弃
     */
    ABANDONED(4, "已放弃");

    @EnumValue
    @JsonValue
    private final Integer val;

    private final String desc;

}
