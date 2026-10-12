package com.cowave.hub.admin.domain.auth.entity.bo;

import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class DingtalkToken extends DingtalkResponse<Void> {

    /**
     * 访问令牌
     */
    private String accessToken;

    /**
     * 有效期，单位秒
     */
    private Long expireIn;

    /**
     * 授权所属企业id
     */
    private String corpId;
}
