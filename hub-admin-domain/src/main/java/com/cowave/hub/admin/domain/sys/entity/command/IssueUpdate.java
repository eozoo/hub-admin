package com.cowave.hub.admin.domain.sys.entity.command;

import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.NotNull;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class IssueUpdate extends IssueCreate {

    /**
     * 问题id
     */
    @NotNull(message = "{admin.issue.id.null}")
    private Long issueId;
}
