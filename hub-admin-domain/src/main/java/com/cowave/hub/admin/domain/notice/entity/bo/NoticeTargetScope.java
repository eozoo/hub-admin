package com.cowave.hub.admin.domain.notice.entity.bo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeTargetScope {

    /**
     * 全部有效租户成员
     */
    private boolean all;

    /**
     * 指定用户id
     */
    @NotNull(message = "{admin.notice.targets.null}")
    private List<@NotNull @Positive Integer> userIds = List.of();

    /**
     * 指定部门id
     */
    @NotNull(message = "{admin.notice.targets.null}")
    private List<@NotNull @Positive Integer> deptIds = List.of();

    /**
     * 指定角色id
     */
    @NotNull(message = "{admin.notice.targets.null}")
    private List<@NotNull @Positive Integer> roleIds = List.of();

    /**
     * 指定范围是否为空
     */
    @JsonIgnore
    public boolean isEmpty() {
        return !all && userIds.isEmpty() && deptIds.isEmpty() && roleIds.isEmpty();
    }
}
