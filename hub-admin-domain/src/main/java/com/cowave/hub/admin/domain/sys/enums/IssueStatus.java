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
public enum IssueStatus implements EnumVal<Integer> {

    /**
     * 打开
     */
    OPEN(0),

    /**
     * 解决
     */
    RESOLVED(1),

    /**
     * 关闭
     */
    CLOSED(2);

    @EnumValue
    @JsonValue
    private final Integer val;
}
