package com.cowave.hub.admin.domain.notice.entity.bo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class SmsAliyunResponse {

    /**
     * 发送结果代码
     */
    @JsonProperty("Code")
    private String code;
}
