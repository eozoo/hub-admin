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

import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class PostQuery {

    /**
     * 所属部门id，空值查询全部岗位
     */
    private Integer deptId;

    /**
     * 岗位名称或编码关键词
     */
    private String keyword;

    /**
     * 岗位类型
     */
    private String postType;

    /**
     * 岗位状态
     */
    private EnableStatus postStatus;
}
