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
public enum IssueReactionTarget implements EnumVal<Integer> {

    /**
     * 正文
     */
    ISSUE(1),

    /**
     * 评论
     */
    COMMENT(2);

    @EnumValue
    @JsonValue
    private final Integer val;
}
