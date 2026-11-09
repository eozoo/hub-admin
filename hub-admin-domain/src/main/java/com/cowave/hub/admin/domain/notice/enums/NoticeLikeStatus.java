/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0.txt
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and limitations under the License.
 */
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
public enum NoticeLikeStatus implements EnumVal<Integer> {

    /**
     * 取消
     */
    CANCEL(0),

    /**
     * 好评
     */
    LIKE(1),

    /**
     * 差评
     */
    DISLIKE(2);

    @EnumValue
    @JsonValue
    private final Integer val;

    public NoticeReactionType toReactionType() {
        return switch (this) {
            case CANCEL -> null;
            case LIKE -> NoticeReactionType.LIKE;
            case DISLIKE -> NoticeReactionType.DISLIKE;
        };
    }
}
