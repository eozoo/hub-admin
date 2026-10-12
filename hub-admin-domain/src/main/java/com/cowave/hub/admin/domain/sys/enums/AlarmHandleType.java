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
public enum AlarmHandleType implements EnumVal<Integer> {

    /**
     * 手动
     */
    MANUAL(1),

    /**
     * 自动
     */
    AUTO(2);

    @EnumValue
    @JsonValue
    private final Integer val;
}
