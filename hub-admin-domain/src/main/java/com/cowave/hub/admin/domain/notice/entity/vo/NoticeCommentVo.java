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
