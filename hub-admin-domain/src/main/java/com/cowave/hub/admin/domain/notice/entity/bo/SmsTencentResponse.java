package com.cowave.hub.admin.domain.notice.entity.bo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class SmsTencentResponse {

    /**
     * 腾讯云响应
     */
    @JsonProperty("Response")
    private Result response;

    @Getter
    @Setter
    public static class Result {

        /**
         * 请求错误
         */
        @JsonProperty("Error")
        private Error error;

        /**
         * 各手机号的发送结果
         */
        @JsonProperty("SendStatusSet")
        private List<Status> statuses;
    }

    @Getter
    @Setter
    public static class Error {
        /**
         * 错误代码
         */
        @JsonProperty("Code")
        private String code;
    }

    @Getter
    @Setter
    public static class Status {

        /**
         * 发送结果代码
         */
        @JsonProperty("Code")
        private String code;
    }
}
