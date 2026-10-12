package com.cowave.hub.admin.controller.sys;

import com.cowave.hub.admin.domain.sys.entity.command.IssueCommentCreate;
import com.cowave.hub.admin.domain.sys.entity.command.IssueCommentUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.IssueCreate;
import com.cowave.hub.admin.domain.sys.entity.command.RatingSubmit;
import com.cowave.hub.admin.domain.sys.entity.pto.RatingPto;
import com.cowave.hub.admin.domain.sys.entity.command.IssueReactionUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.IssueStatusUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.IssueUpdate;
import com.cowave.hub.admin.domain.sys.entity.pto.IssuePto;
import com.cowave.hub.admin.domain.sys.entity.pto.IssueCommentPto;
import com.cowave.hub.admin.domain.sys.entity.query.IssueQuery;
import com.cowave.hub.admin.service.sys.SysIssueService;
import com.cowave.zoo.http.client.response.Response;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 评分留言
 *
 * @order 18
 * @author shanhuiming
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/issue")
public class SysIssueController {
    private final SysIssueService issueService;


    /**
     * 列表
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @GetMapping
    public Response<Response.Page<IssuePto>> list(@Validated IssueQuery query,
                                                  @RequestParam(defaultValue = "1") long pageIndex,
                                                  @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(issueService.list(query, pageIndex, pageSize));
    }

    /**
     * 详情
     *
     * @param id 问题id
     */
    @GetMapping("/{id}")
    public Response<IssuePto> info(@NotNull(message = "{admin.issue.id.null}") @PathVariable Long id) {
        return Response.success(issueService.info(id));
    }

    /**
     * 新增
     */
    @PostMapping
    public Response<Void> add(@Validated @RequestBody IssueCreate issueCreate) {
        issueService.add(issueCreate);
        return Response.success();
    }

    /**
     * 修改
     */
    @PatchMapping
    public Response<Void> edit(@Validated @RequestBody IssueUpdate issueUpdate) {
        issueService.edit(issueUpdate);
        return Response.success();
    }

    /**
     * 删除
     *
     * @param id 问题id
     */
    @DeleteMapping("/{id}")
    public Response<Void> delete(@NotNull(message = "{admin.issue.id.null}") @PathVariable Long id) {
        issueService.delete(id);
        return Response.success();
    }

    /**
     * 修改状态
     */
    @PatchMapping("/status")
    public Response<Void> updateStatus(@Validated @RequestBody IssueStatusUpdate statusUpdate) {
        issueService.updateStatus(statusUpdate);
        return Response.success();
    }

    /**
     * 评论列表
     *
     * @param issueId 问题id
     */
    @GetMapping("/comment")
    public Response<List<IssueCommentPto>> commentList(@NotNull(message = "{admin.issue.id.null}") Long issueId) {
        return Response.success(issueService.commentList(issueId));
    }

    /**
     * 新增评论
     */
    @PostMapping("/comment")
    public Response<Void> commentAdd(@Validated @RequestBody IssueCommentCreate commentCreate) {
        issueService.commentAdd(commentCreate);
        return Response.success();
    }

    /**
     * 修改评论
     */
    @PatchMapping("/comment")
    public Response<Void> commentEdit(@Validated @RequestBody IssueCommentUpdate commentUpdate) {
        issueService.commentEdit(commentUpdate);
        return Response.success();
    }

    /**
     * 删除评论
     *
     * @param id 评论id
     */
    @DeleteMapping("/comment/{id}")
    public Response<Void> commentDelete(@NotNull(message = "{admin.issue.comment.id.null}") @PathVariable Long id) {
        issueService.commentDelete(id);
        return Response.success();
    }

    /**
     * 评价
     */
    @PatchMapping("/reaction")
    public Response<Void> react(@Validated @RequestBody IssueReactionUpdate reactionUpdate) {
        issueService.react(reactionUpdate);
        return Response.success();
    }

    /**
     * 评分统计
     */
    @GetMapping("/rating")
    public Response<RatingPto> rating() {
        return Response.success(issueService.rating());
    }

    /**
     * 提交评分
     */
    @PatchMapping("/rating")
    public Response<Void> rate(@Validated @RequestBody RatingSubmit ratingSubmit) {
        issueService.rate(ratingSubmit);
        return Response.success();
    }

}
