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
public enum NoticePriority implements EnumVal<Integer> {

    /**
     * 普通
     */
    NORMAL(0),

    /**
     * 重要
     */
    IMPORTANT(1),

    /**
     * 紧急
     */
    URGENT(2);

    @EnumValue
    @JsonValue
    private final Integer val;
}
