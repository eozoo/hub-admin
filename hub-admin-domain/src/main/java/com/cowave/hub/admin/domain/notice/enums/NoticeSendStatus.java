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
public enum NoticeSendStatus implements EnumVal<Integer> {

    /**
     * 失败
     */
    FAILURE(0, "发送失败"),

    /**
     * 成功
     */
    SUCCESS(1, "发送成功");

    @EnumValue
    @JsonValue
    private final Integer val;

    private final String desc;

}
