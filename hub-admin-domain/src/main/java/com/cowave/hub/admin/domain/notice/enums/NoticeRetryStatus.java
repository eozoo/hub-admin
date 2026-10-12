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
public enum NoticeRetryStatus implements EnumVal<Integer> {

    /**
     * 无需重试
     */
    NONE(0, "无需重试"),

    /**
     * 待重试
     */
    PENDING(1, "待重试"),

    /**
     * 重试中
     */
    RETRYING(2, "重试中"),

    /**
     * 重试成功
     */
    SUCCESS(3, "重试成功"),

    /**
     * 已放弃
     */
    ABANDONED(4, "已放弃");

    @EnumValue
    @JsonValue
    private final Integer val;

    private final String desc;

}
