package com.cowave.hub.admin.domain.sys.entity.command;

import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.cowave.hub.admin.domain.sys.enums.IssueStatus;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class IssueStatusUpdate {

    /**
     * 问题id
     */
    @NotNull(message = "{admin.issue.id.null}")
    private Long issueId;

    /**
     * 目标状态
     */
    @NotNull(message = "{admin.issue.status.null}")
    private IssueStatus status;

    /**
     * 处理说明
     */
    @Size(max = 2000, message = "{admin.issue.remark.length}")
    private String remark;
}
