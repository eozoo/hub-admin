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
