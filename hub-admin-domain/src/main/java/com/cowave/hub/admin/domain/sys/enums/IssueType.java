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
public enum IssueType implements EnumVal<Integer> {

    /**
     * 缺陷
     */
    BUG(1),

    /**
     * 建议
     */
    SUGGESTION(2);

    @EnumValue
    @JsonValue
    private final Integer val;
}
