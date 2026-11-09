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
