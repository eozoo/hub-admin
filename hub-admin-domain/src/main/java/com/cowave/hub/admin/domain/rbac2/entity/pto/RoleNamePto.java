package com.cowave.hub.admin.domain.rbac2.entity.pto;

import com.cowave.hub.admin.domain.rbac2.entity.SysRole;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class RoleNamePto {

    /**
     * 角色id
     */
    private Integer roleId;

    /**
     * 角色名称
     */
    private String roleName;

    public static RoleNamePto fromRole(SysRole role) {
        RoleNamePto pto = new RoleNamePto();
        pto.setRoleId(role.getRoleId());
        pto.setRoleName(role.getRoleName());
        return pto;
    }
}
