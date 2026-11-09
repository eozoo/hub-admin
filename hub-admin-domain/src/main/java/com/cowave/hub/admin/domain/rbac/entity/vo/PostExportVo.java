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
package com.cowave.hub.admin.domain.rbac.entity.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.cowave.hub.admin.domain.rbac.entity.dto.PostDto;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.zoo.framework.support.excel.EnumValConverter;
import com.cowave.zoo.tools.Converts;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
@ExcelIgnoreUnannotated
@ColumnWidth(24)
public class PostExportVo {

    /**
     * 岗位名称
     */
    @ExcelProperty("岗位名称")
    private String postName;

    /**
     * 岗位编码
     */
    @ExcelProperty("岗位编码")
    private String postCode;

    /**
     * 岗位类型
     */
    @ExcelProperty("岗位类型")
    private String postType;

    /**
     * 岗位级别
     */
    @ExcelProperty("岗位级别")
    private Integer postLevel;

    /**
     * 上级岗位
     */
    @ExcelProperty("上级岗位")
    private String parentName;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态", converter = EnumValConverter.class)
    private EnableStatus postStatus;

    /**
     * 备注
     */
    @ExcelProperty("备注")
    private String remark;

    public static PostExportVo fromPost(PostDto post) {
        return Converts.copyProperties(post, PostExportVo.class);
    }
}
