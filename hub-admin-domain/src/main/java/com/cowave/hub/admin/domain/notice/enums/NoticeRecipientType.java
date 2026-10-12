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
public enum NoticeRecipientType implements EnumVal<String> {

    /**
     * 用户/企业成员
     */
    USER("user"),

    /**
     * 邮箱/手机号
     */
    ADDRESS("address"),

    /**
     * 群机器人
     */
    WEBHOOK("webhook");

    @EnumValue
    @JsonValue
    private final String val;
}
