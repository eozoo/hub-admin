package com.cowave.hub.admin.domain.auth.entity.bo;

import lombok.Getter;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class WechatUser extends WechatResponse {

    /**
     * 企业id
     */
    private String corpId;

    /**
     * 企业成员id
     */
    @JsonProperty("userid")
    private String userId;

    /**
     * 用户名称
     */
    private String name;

    /**
     * 头像地址
     */
    private String avatar;

    /**
     * 用户邮箱
     */
    private String email;

    public String subject() {
        return corpId + ":" + userId;
    }
}
