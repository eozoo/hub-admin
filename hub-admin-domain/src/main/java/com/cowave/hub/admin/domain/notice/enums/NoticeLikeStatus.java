package com.cowave.hub.admin.domain.notice.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.cowave.zoo.tools.EnumVal;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * @author shanhuiming
 */
@Getter
@RequiredArgsConstructor
public enum NoticeLikeStatus implements EnumVal<Integer> {

    /**
     * 取消
     */
    CANCEL(0),

    /**
     * 好评
     */
    LIKE(1),

    /**
     * 差评
     */
    DISLIKE(2);

    @EnumValue
    @JsonValue
    private final Integer val;

    public NoticeReactionType toReactionType() {
        return switch (this) {
            case CANCEL -> null;
            case LIKE -> NoticeReactionType.LIKE;
            case DISLIKE -> NoticeReactionType.DISLIKE;
        };
    }
}
