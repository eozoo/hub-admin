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
public enum NoticeStatus implements EnumVal<Integer> {

    /**
     * 草稿
     */
    DRAFT(0),

    /**
     * 待发布
     */
    PENDING(1),

    /**
     * 发布中
     */
    PUBLISHING(2),

    /**
     * 已发布
     */
    PUBLISHED(3),

    /**
     * 已撤回
     */
    REVOKED(4),

    /**
     * 已过期
     */
    EXPIRED(5),

    /**
     * 发布失败
     */
    FAILED(6);

    @EnumValue
    @JsonValue
    private final Integer val;
}
