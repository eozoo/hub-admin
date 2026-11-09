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
import jakarta.validation.constraints.Positive;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class IssueCommentCreate {

    /**
     * 问题id
     */
    @NotNull(message = "{admin.issue.id.null}")
    private Long issueId;

    /**
     * 回复的评论id，空值表示新评论
     */
    @Positive(message = "{admin.issue.comment.parent.invalid}")
    private Long parentId;

    /**
     * 评论正文
     */
    @NotBlank(message = "{admin.issue.content.null}")
    @Size(max = 50000, message = "{admin.issue.content.length}")
    private String content;
}
