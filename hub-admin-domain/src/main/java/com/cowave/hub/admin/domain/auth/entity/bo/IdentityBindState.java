package com.cowave.hub.admin.domain.auth.entity.bo;

import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class IdentityBindState {

    /**
     * 用户ID
     */
    private Integer userId;

    /**
     * 认证方ID
     */
    private Integer providerId;
}
