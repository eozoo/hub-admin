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
package com.cowave.hub.admin.domain.sys.entity.vo;

import com.cowave.hub.admin.domain.sys.entity.SysDict;
import com.cowave.zoo.framework.helper.redis.dict.CustomValueParser;
import com.cowave.zoo.tools.Converts;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class DictValueVo {

    /**
     * 字典ID
     */
    private Long dictId;

    /**
     * 类型编码
     */
    private String typeCode;

    /**
     * 字典编码
     */
    private String dictCode;

    /**
     * 字典名称
     */
    private String dictName;

    /**
     * 字典值
     */
    private Object dictValue;

    /**
     * 展示样式
     */
    private String css;

    /**
     * 是否默认项
     */
    private Integer isDefault;

    /**
     * 字典排序
     */
    private Integer dictOrder;

    public static DictValueVo fromDict(SysDict dict) {
        DictValueVo vo = Converts.copyProperties(dict, DictValueVo.class);
        vo.setDictValue(CustomValueParser.getValue(dict.getDictValue(), dict.getValueType(), dict.getValueParser()));
        return vo;
    }
}
