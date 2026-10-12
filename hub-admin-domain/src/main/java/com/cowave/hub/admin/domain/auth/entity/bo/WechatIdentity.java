package com.cowave.hub.admin.domain.auth.entity.bo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class WechatIdentity extends WechatResponse {

    /**
     * 企业成员id
     */
    @JsonProperty("userid")
    private String userId;
}
