package com.cowave.hub.admin.domain.sys.enums;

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
public enum AlarmStatus implements EnumVal<Integer> {

    /**
     * 未解决
     */
    UNRESOLVED(0, "未解决"),

    /**
     * 误报
     */
    FALSE_POSITIVE(1, "误报"),

    /**
     * 待确认
     */
    PENDING(2, "待确认"),

    /**
     * 已解决
     */
    RESOLVED(3, "已解决");

    @EnumValue
    @JsonValue
    private final Integer val;

    private final String desc;
}
