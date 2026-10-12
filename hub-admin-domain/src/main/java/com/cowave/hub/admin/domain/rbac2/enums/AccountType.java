package com.cowave.hub.admin.domain.rbac2.enums;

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
public enum AccountType implements EnumVal<Integer> {

    /**
     * 虚拟账号
     */
    VIRTUAL(1),

    /**
     * 运营账号
     */
    OPERATIONS(2),

    /**
     * 普通账号
     */
    NORMAL(3);

    @EnumValue
    @JsonValue
    private final Integer val;
}
