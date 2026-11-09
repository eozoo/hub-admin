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
package com.cowave.hub.admin.domain.sys.entity.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class RatingDto {

    /**
     * 平均评分，无评分时为空
     */
    private BigDecimal averageScore;

    /**
     * 评分人数
     */
    private Long scoreCount;

    /**
     * 本人当前评分，未评分时为空
     */
    private Integer myScore;
}
