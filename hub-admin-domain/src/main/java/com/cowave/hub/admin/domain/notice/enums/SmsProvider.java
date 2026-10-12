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
public enum SmsProvider implements EnumVal<String> {

    /**
     * 阿里云
     */
    ALIYUN("aliyun"),

    /**
     * 腾讯云
     */
    TENCENT("tencent");

    @EnumValue
    @JsonValue
    private final String val;
}
