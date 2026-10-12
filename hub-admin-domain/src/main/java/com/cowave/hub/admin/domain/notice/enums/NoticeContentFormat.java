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
public enum NoticeContentFormat implements EnumVal<Integer> {

    /**
     * 纯文本
     */
    TEXT(1),

    /**
     * HTML
     */
    HTML(2),

    /**
     * Markdown
     */
    MARKDOWN(3),

    /**
     * 富文本
     */
    RICH_TEXT(4),

    /**
     * 消息卡片
     */
    CARD(5);

    @EnumValue
    @JsonValue
    private final Integer val;
}
