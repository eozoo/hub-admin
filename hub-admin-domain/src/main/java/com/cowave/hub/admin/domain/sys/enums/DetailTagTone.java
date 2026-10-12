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
public enum DetailTagTone implements EnumVal<String> {

    /**
     * 普通
     */
    INFO("info"),

    /**
     * 主要
     */
    PRIMARY("primary"),

    /**
     * 成功
     */
    SUCCESS("success"),

    /**
     * 警告
     */
    WARNING("warning"),

    /**
     * 危险
     */
    DANGER("danger");

    @EnumValue
    @JsonValue
    private final String val;

}

