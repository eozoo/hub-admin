package com.cowave.hub.admin.domain.sys.entity.command;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class RatingSubmit {

    /**
     * 使用评分
     */
    @NotNull(message = "{admin.rating.score.null}")
    @Min(value = 1, message = "{admin.rating.score.range}")
    @Max(value = 5, message = "{admin.rating.score.range}")
    private Integer score;
}
