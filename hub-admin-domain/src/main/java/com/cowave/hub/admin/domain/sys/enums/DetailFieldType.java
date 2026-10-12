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
public enum DetailFieldType implements EnumVal<String> {

    /**
     * 文本
     */
    TEXT("text"),

    /**
     * 多行文本
     */
    MULTILINE("multiline"),

    /**
     * 数字
     */
    NUMBER("number"),

    /**
     * 日期时间
     */
    DATETIME("datetime"),

    /**
     * 标签
     */
    TAG("tag"),

    /**
     * 链接
     */
    LINK("link"),

    /**
     * 图片
     */
    IMAGE("image"),

    /**
     * JSON
     */
    JSON("json");

    @EnumValue
    @JsonValue
    private final String val;

}

