package com.cowave.hub.admin.domain.auth.entity.bo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class WechatSendResponse extends WechatResponse {

    /**
     * 无效的接收成员
     */
    @JsonProperty("invaliduser")
    private String invalidUser;

    /**
     * 未获得许可的接收成员
     */
    @JsonProperty("unlicenseduser")
    private String unlicensedUser;
}
