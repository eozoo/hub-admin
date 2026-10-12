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
public enum NoticeRetryPolicy implements EnumVal<Integer> {

    /**
     * 固定间隔
     */
    FIXED(1),

    /**
     * 指数退避
     */
    EXPONENTIAL(2);

    @EnumValue
    @JsonValue
    private final Integer val;

}
