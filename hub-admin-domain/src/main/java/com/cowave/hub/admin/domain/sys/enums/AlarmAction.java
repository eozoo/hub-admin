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
public enum AlarmAction implements EnumVal<Integer> {

    /**
     * 首次上报
     */
    CREATE(0),

    /**
     * 标记误报
     */
    FALSE_POSITIVE(1),

    /**
     * 标记待确认
     */
    PENDING(2),

    /**
     * 标记已解决
     */
    RESOLVE(3),

    /**
     * 已解决的告警重新打开
     */
    REOPEN(4),

    /**
     * 从误报或待确认改回未解决
     */
    UNRESOLVED(5);

    @EnumValue
    @JsonValue
    private final Integer val;
}
