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
public enum IssueCommentType implements EnumVal<Integer> {

    /**
     * 普通评论
     */
    COMMENT(0),

    /**
     * 状态变更
     */
    STATUS_CHANGE(1);

    @EnumValue
    @JsonValue
    private final Integer val;
}
