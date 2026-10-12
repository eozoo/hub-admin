package com.cowave.hub.admin.domain.sys.entity.pto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class RatingPto {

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
