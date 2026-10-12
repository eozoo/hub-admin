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
public enum NoticeRecordMode implements EnumVal<Integer> {

    /**
     * 不记录
     */
    NONE(0),

    /**
     * 全记录
     */
    ALL(1),

    /**
     * 仅失败
     */
    FAILURE(2);

    @EnumValue
    @JsonValue
    private final Integer val;

}
