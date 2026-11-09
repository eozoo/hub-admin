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
package com.cowave.hub.admin.domain.notice.entity.vo;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeComment;
import com.cowave.hub.admin.domain.notice.enums.NoticeReactionType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import java.util.Objects;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeCommentVo extends SysNoticeComment {

    /**
     * 当前用户的评价
     */
    private NoticeReactionType reactionType;

    /**
     * 是否由当前用户发表
     */
    private Boolean isMine;

    public static NoticeCommentVo fromComment(SysNoticeComment comment, Integer userId, NoticeReactionType reactionType) {
        NoticeCommentVo vo = new NoticeCommentVo();
        BeanUtils.copyProperties(comment, vo);
        vo.setIsMine(Objects.equals(userId, comment.getCommentUserId()));
        vo.setReactionType(reactionType);
        return vo;
    }
}
