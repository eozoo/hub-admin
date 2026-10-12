package com.cowave.hub.admin.domain.auth.entity.bo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class WechatResponse {

    /**
     * 平台错误码
     */
    @JsonProperty("errcode")
    private Integer errorCode;

    public void checkError() {
        if (errorCode != null && errorCode != 0) {
            throw new IllegalStateException("Wechat API error: " + errorCode);
        }
    }
}
