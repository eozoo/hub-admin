package com.cowave.hub.admin.domain.auth.entity.bo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class DingtalkUser extends DingtalkResponse<Void> {

    /**
     * 企业id
     */
    private String corpId;

    /**
     * 用户标识
     */
    private String unionId;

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
