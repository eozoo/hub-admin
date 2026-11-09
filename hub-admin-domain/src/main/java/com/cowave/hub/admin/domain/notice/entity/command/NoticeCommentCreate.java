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
package com.cowave.hub.admin.domain.notice.entity.command;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeComment;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeCommentCreate {

    /**
     * 消息id
     */
    @NotNull(message = "{admin.notice.id.null}")
    private Long noticeId;

    /**
     * 回复评论id，空值表示新评论
     */
    @Positive(message = "{admin.notice.comment.parent.invalid}")
    private Long parentId;

    /**
     * 评论内容
     */
    @NotBlank(message = "{admin.notice.comment.content.null}")
    @Size(max = 2000, message = "{admin.notice.comment.content.length}")
    private String content;

    public SysNoticeComment newComment() {
        SysNoticeComment comment = new SysNoticeComment();
        comment.setNoticeId(noticeId);
        comment.setContent(content.trim());
        return comment;
    }
}
