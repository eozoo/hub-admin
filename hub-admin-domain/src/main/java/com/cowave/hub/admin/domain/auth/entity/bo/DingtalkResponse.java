package com.cowave.hub.admin.domain.auth.entity.bo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class DingtalkResponse<T> {

    /**
     * 平台错误码
     */
    @JsonProperty("errcode")
    private Integer errorCode;

    /**
     * 接口业务结果
     */
    private T result;

    public void checkError() {
        if (errorCode != null && errorCode != 0) {
            throw new IllegalStateException("Dingtalk API error: " + errorCode);
        }
    }
}
