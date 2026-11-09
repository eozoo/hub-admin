/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0.txt
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and limitations under the License.
 */
package com.cowave.hub.admin.controller.notice;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeReaction;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeCommentCreate;
import com.cowave.hub.admin.domain.notice.entity.dto.NoticeMsgDto;
import com.cowave.hub.admin.domain.notice.entity.query.NoticeMsgQuery;
import com.cowave.hub.admin.domain.notice.entity.vo.NoticeCommentVo;
import com.cowave.hub.admin.domain.notice.entity.vo.NoticeMsgVo;
import com.cowave.hub.admin.domain.notice.enums.NoticeReactionTarget;
import com.cowave.hub.admin.domain.notice.enums.NoticeLikeStatus;
import com.cowave.hub.admin.service.notice.NoticeMsgService;
import com.cowave.zoo.http.client.response.Response;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 消息接收
 *
 * @order 27
 * @author shanhuiming
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/notice/msg")
public class NoticeMsgController {
    private final NoticeMsgService msgService;

    /**
     * 消息列表
     *
     * @param pageIndex 页码
     * @param pageSize 每页条数
     */
    @GetMapping
    public Response<Response.Page<NoticeMsgDto>> msgList(NoticeMsgQuery query,
                                                         @RequestParam(defaultValue = "1") long pageIndex,
                                                         @RequestParam(defaultValue = "10") long pageSize) {
        return Response.page(msgService.msgList(query, pageIndex, pageSize));
    }

    /**
     * 消息详情
     *
     * @param noticeId 消息id
     */
    @GetMapping("/{noticeId}")
    public Response<NoticeMsgVo> info(@PathVariable Long noticeId) {
        return Response.success(msgService.info(noticeId));
    }

    /**
     * 阅读消息
     *
     * @param noticeId 消息id
     */
    @PatchMapping("/read/{noticeId}")
    public Response<Void> msgRead(@PathVariable Long noticeId) {
        msgService.msgRead(noticeId);
        return Response.success();
    }

    /**
     * 删除消息
     *
     * @param msgId 接收记录id
     */
    @DeleteMapping("/{msgId}")
    public Response<Void> msgDelete(@PathVariable Long msgId) {
        msgService.msgDelete(msgId);
        return Response.success();
    }

    /**
     * 未读消息计数
     */
    @GetMapping("/unread")
    public Response<Long> msgUnReadCount() {
        return Response.success(msgService.msgUnReadCount());
    }

    /**
     * 消息好评差评
     *
     * @param noticeId 消息id
     * @param likeStatus 评价操作
     */
    @PatchMapping("/like/{noticeId}")
    public Response<Void> msgLike(@PathVariable Long noticeId,
                                  @NotNull(message = "{admin.notice.reaction.invalid}") NoticeLikeStatus likeStatus) {
        msgService.msgLike(noticeId, likeStatus);
        return Response.success();
    }

    /**
     * 评论列表
     *
     * @param noticeId 消息id
     */
    @GetMapping("/comment/{noticeId}")
    public Response<List<NoticeCommentVo>> commentList(@PathVariable Long noticeId) {
        return Response.success(msgService.commentList(noticeId));
    }

    /**
     * 新增评论
     */
    @PostMapping("/comment")
    public Response<Void> commentAdd(@Validated @RequestBody NoticeCommentCreate commentCreate) {
        msgService.commentAdd(commentCreate);
        return Response.success();
    }

    /**
     * 删除评论
     *
     * @param commentId 评论id
     */
    @DeleteMapping("/comment/{commentId}")
    public Response<Void> commentDelete(@PathVariable Long commentId) {
        msgService.commentDelete(commentId);
        return Response.success();
    }

    /**
     * 评论置顶
     *
     * @param commentId 评论id
     * @param pinned 是否置顶
     */
    @PatchMapping("/comment/pin/{commentId}")
    public Response<Void> commentPin(@PathVariable Long commentId,
                                     @NotNull(message = "{admin.notice.comment.pin.null}") Boolean pinned) {
        msgService.commentPin(commentId, pinned);
        return Response.success();
    }

    /**
     * 评论好评差评
     *
     * @param commentId 评论id
     * @param likeStatus 评价操作
     */
    @PatchMapping("/comment/like/{commentId}")
    public Response<Void> commentLike(@PathVariable Long commentId,
                                      @NotNull(message = "{admin.notice.reaction.invalid}") NoticeLikeStatus likeStatus) {
        msgService.commentLike(commentId, likeStatus);
        return Response.success();
    }

    /**
     * 点赞人列表
     *
     * @param targetType 评价目标类型
     * @param targetId 评价目标id
     */
    @GetMapping("/like")
    public Response<List<SysNoticeReaction>> likeList(@NotNull(message = "{admin.notice.reaction.target.null}") NoticeReactionTarget targetType,
                                                      @NotNull(message = "{admin.notice.reaction.target.null}") Long targetId) {
        return Response.success(msgService.likeList(targetType, targetId));
    }
}
