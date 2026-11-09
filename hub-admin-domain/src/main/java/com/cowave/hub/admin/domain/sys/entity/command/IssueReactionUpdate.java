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
import jakarta.validation.constraints.NotNull;
import com.cowave.hub.admin.domain.sys.enums.IssueReactionTarget;
import com.cowave.hub.admin.domain.sys.enums.IssueReactionType;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class IssueReactionUpdate {

    /**
     * 问题id
     */
    @NotNull(message = "{admin.issue.id.null}")
    private Long issueId;

    /**
     * 目标类型
     */
    @NotNull(message = "{admin.issue.reaction.target.null}")
    private IssueReactionTarget targetType;

    /**
     * 问题或评论id
     */
    @NotNull(message = "{admin.issue.reaction.target.null}")
    private Long targetId;

    /**
     * 评价操作
     */
    @NotNull(message = "{admin.issue.reaction.type.null}")
    private IssueReactionType reactionType;
}
