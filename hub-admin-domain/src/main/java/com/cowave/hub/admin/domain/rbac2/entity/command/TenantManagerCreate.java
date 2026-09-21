package com.cowave.hub.admin.domain.rbac2.entity.command;

import com.cowave.hub.admin.domain.rbac2.entity.SysUser;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class TenantManagerCreate {

    /**
     * 租户 ID
     */
    @NotNull(message = "{admin.tenant.id.null}")
    @Positive
    private Integer tenantId;

    /**
     * 用户账号
     */
    @NotBlank(message = "{admin.user.account.null}")
    @Size(max = 64)
    private String userAccount;

    /**
     * 用户名称
     */
    @NotBlank(message = "{admin.user.name.null}")
    @Size(max = 64)
    private String userName;

    /**
     * 初始密码
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank(message = "{admin.user.passwd.null}")
    @Size(min = 6, max = 72)
    private String userPasswd;

    public SysUser newUser() {
        SysUser user = new SysUser();
        user.setUserAccount(getUserAccount());
        user.setUserName(userName);
        return user;
    }
}
