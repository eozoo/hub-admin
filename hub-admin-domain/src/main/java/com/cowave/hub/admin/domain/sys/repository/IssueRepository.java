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
package com.cowave.hub.admin.domain.sys.repository;

import com.cowave.hub.admin.domain.sys.entity.SysIssueRating;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.sys.repository.facade.IssueRepositoryFacade;
import com.cowave.hub.admin.domain.sys.entity.SysIssue;
import com.cowave.hub.admin.domain.sys.entity.SysIssueComment;
import com.cowave.hub.admin.domain.sys.entity.SysIssueReaction;
import com.cowave.hub.admin.domain.sys.enums.IssueStatus;

/**
 * @author shanhuiming
 */
public interface IssueRepository extends IssueRepositoryFacade, IService<SysIssue> {

    /**
     * 修改
     */
    boolean update(SysIssue issue);

    /**
     * 删除
     */
    boolean delete(SysIssue issue);

    /**
     * 修改状态
     */
    boolean updateStatus(SysIssue issue, IssueStatus beforeStatus);

    /**
     * 新增评论
     */
    void saveComment(SysIssueComment comment);

    /**
     * 修改评论
     */
    boolean updateComment(SysIssueComment comment);

    /**
     * 删除评论
     */
    boolean deleteComment(SysIssueComment comment);

    /**
     * 新增评价
     */
    boolean saveReaction(SysIssueReaction reaction);

    /**
     * 修改评价
     */
    boolean updateReaction(SysIssueReaction preReaction, SysIssueReaction reaction);

    /**
     * 取消评价
     */
    boolean removeReaction(SysIssueReaction preReaction);

    /**
     * 更新问题统计
     */
    boolean updateCounts(Long issueId, int comments, int likes, int dislikes);

    /**
     * 更新评论评价统计
     */
    boolean updateCommentCounts(Long commentId, int likes, int dislikes);

    /**
     * 评分
     */
    int rate(SysIssueRating rating);

}
