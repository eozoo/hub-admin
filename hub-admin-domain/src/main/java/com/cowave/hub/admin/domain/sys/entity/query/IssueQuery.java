package com.cowave.hub.admin.domain.sys.entity.query;

import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.Size;
import com.cowave.hub.admin.domain.sys.enums.IssueType;
import com.cowave.hub.admin.domain.sys.enums.IssueStatus;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class IssueQuery {

    /**
     * 关键词
     */
    @Size(max = 200, message = "{admin.issue.title.length}")
    private String keyword;

    /**
     * 问题类型
     */
    private IssueType issueType;

    /**
     * 处理状态
     */
    private IssueStatus status;

    /**
     * 是否我提交的
     */
    private Boolean mine;
}
