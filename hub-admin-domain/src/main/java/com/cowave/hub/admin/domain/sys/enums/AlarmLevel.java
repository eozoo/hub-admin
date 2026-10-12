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
public enum AlarmLevel implements EnumVal<Integer> {

    /**
     * 提示
     */
    INFO(1, "提示"),

    /**
     * 普通
     */
    NORMAL(2, "普通"),

    /**
     * 重要
     */
    IMPORTANT(3, "重要"),

    /**
     * 严重
     */
    SEVERE(4, "严重"),

    /**
     * 灾难
     */
    CRITICAL(5, "灾难");

    @EnumValue
    @JsonValue
    private final Integer val;

    private final String desc;
}
