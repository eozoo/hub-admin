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
public enum AttachType implements EnumVal<String> {

    /**
     * 图标
     */
    LOGO("logo"),

    /**
     * 头像
     */
    AVATAR("avatar"),

    /**
     * 图片
     */
    IMAGE("image"),

    /**
     * 文档
     */
    DOCUMENT("document");

    @EnumValue
    @JsonValue
    private final String val;
}
