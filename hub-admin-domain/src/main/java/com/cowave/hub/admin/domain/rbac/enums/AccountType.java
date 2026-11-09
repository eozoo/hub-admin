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
package com.cowave.hub.admin.domain.rbac.enums;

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
public enum AccountType implements EnumVal<Integer> {

    /**
     * 虚拟账号
     */
    VIRTUAL(1, "虚拟账号"),

    /**
     * 运营账号
     */
    OPERATIONS(2, "运营账号"),

    /**
     * 普通账号
     */
    NORMAL(3, "普通账号");

    @EnumValue
    @JsonValue
    private final Integer val;

    /**
     * 导出描述
     */
    private final String desc;
}
