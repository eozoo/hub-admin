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
package com.cowave.hub.admin.domain.sys.entity.dto;

import com.cowave.hub.admin.domain.sys.entity.SysDict;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DictCodeDto {

    /**
     * 类型编码
     */
    private String typeCode;

    /**
     * 字典编码
     */
    private String dictCode;

    public static DictCodeDto fromDict(SysDict dict) {
        return new DictCodeDto(dict.getTypeCode(), dict.getDictCode());
    }
}
