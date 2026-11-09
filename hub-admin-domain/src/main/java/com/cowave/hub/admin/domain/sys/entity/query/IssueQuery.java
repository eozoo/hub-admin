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
package com.cowave.hub.admin.domain.sys.entity.query;

import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.Size;
import com.cowave.hub.admin.domain.sys.enums.IssueType;
import com.cowave.hub.admin.domain.sys.enums.IssueStatus;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class IssueQuery {

    /**
     * 关键词
     */
    @Size(max = 200, message = "{admin.issue.title.length}")
    private String keyword;

    /**
     * 问题类型
     */
    private IssueType issueType;

    /**
     * 处理状态
     */
    private IssueStatus status;

    /**
     * 是否我提交的
     */
    private Boolean mine;
}
