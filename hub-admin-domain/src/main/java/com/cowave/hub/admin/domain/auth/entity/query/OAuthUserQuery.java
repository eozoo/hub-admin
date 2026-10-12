package com.cowave.hub.admin.domain.auth.entity.query;

import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class OAuthUserQuery {

    /**
     * OAuth认证方账号
     */
    private String userAccount;
}
