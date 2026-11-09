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
package com.cowave.hub.admin.domain.sys.entity.command;

import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.cowave.hub.admin.domain.sys.enums.IssueType;
import com.cowave.hub.admin.domain.sys.entity.SysIssue;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class IssueCreate {

    /**
     * 标题
     */
    @NotBlank(message = "{admin.issue.title.null}")
    @Size(max = 200, message = "{admin.issue.title.length}")
    private String title;

    /**
     * 正文
     */
    @NotBlank(message = "{admin.issue.content.null}")
    @Size(max = 200000, message = "{admin.issue.content.length}")
    private String content;

    /**
     * 问题类型
     */
    @NotNull(message = "{admin.issue.type.null}")
    private IssueType issueType;

    public SysIssue newIssue() {
        SysIssue issue = new SysIssue();
        issue.setTitle(title.trim());
        issue.setContent(content);
        issue.setIssueType(issueType);
        return issue;
    }
}
