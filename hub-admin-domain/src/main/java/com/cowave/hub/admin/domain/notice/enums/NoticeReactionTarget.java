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
public enum NoticeReactionTarget implements EnumVal<Integer> {

    /**
     * 消息
     */
    NOTICE(1),

    /**
     * 评论
     */
    COMMENT(2);

    @EnumValue
    @JsonValue
    private final Integer val;
}
