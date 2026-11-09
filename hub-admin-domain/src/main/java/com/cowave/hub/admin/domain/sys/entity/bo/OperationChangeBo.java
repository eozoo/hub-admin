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
package com.cowave.hub.admin.domain.sys.entity.bo;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Map;

/**
 * @author shanhuiming
 */
@Getter
@RequiredArgsConstructor
public class OperationChangeBo {

    /**
     * 变更快照标识，与历史原记录快照区分
     */
    private final String snapshotType = "change";

    /**
     * 修改前的业务字段
     */
    private final Map<String, Object> before;

    /**
     * 本次设置的业务字段；是否成功以日志结果为准
     */
    private final Map<String, Object> after;

    /**
     * 关联字段的标识及当时名称，避免依赖当前数据解释历史操作
     */
    private final Map<String, Map<String, String>> names;
}
