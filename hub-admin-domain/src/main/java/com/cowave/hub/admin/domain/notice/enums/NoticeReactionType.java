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
public enum NoticeReactionType implements EnumVal<Integer> {

    /**
     * 点赞
     */
    LIKE(1),

    /**
     * 差评
     */
    DISLIKE(2);

    @EnumValue
    @JsonValue
    private final Integer val;
}
