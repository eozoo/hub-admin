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
public enum NoticeCommentStatus implements EnumVal<Integer> {

    /**
     * 屏蔽
     */
    BLOCKED(0),

    /**
     * 正常
     */
    NORMAL(1);

    @EnumValue
    @JsonValue
    private final Integer val;
}
