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
package com.cowave.hub.admin.service.sys;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.command.IssueCommentCreate;
import com.cowave.hub.admin.domain.sys.entity.command.IssueCommentUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.IssueCreate;
import com.cowave.hub.admin.domain.sys.entity.command.RatingSubmit;
import com.cowave.hub.admin.domain.sys.entity.dto.RatingDto;
import com.cowave.hub.admin.domain.sys.entity.command.IssueReactionUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.IssueStatusUpdate;
import com.cowave.hub.admin.domain.sys.entity.command.IssueUpdate;
import com.cowave.hub.admin.domain.sys.entity.dto.IssueDto;
import com.cowave.hub.admin.domain.sys.entity.dto.IssueCommentDto;
import com.cowave.hub.admin.domain.sys.entity.query.IssueQuery;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface IssueService {

    /**
     * 列表
     */
    Page<IssueDto> list(IssueQuery query, long pageIndex, long pageSize);

    /**
     * 详情
     */
    IssueDto info(Long id);

    /**
     * 新增
     */
    void add(IssueCreate issueCreate);

    /**
     * 修改
     */
    void update(IssueUpdate issueUpdate);

    /**
     * 删除
     */
    void delete(Long id);

    /**
     * 修改状态
     */
    void updateStatus(IssueStatusUpdate statusUpdate);

    /**
     * 评论列表
     */
    List<IssueCommentDto> commentList(Long issueId);

    /**
     * 新增评论
     */
    void commentAdd(IssueCommentCreate commentCreate);

    /**
     * 修改评论
     */
    void commentUpdate(IssueCommentUpdate commentUpdate);

    /**
     * 删除评论
     */
    void commentDelete(Long id);

    /**
     * 评价
     */
    void react(IssueReactionUpdate reactionUpdate);

    /**
     * 评分统计
     */
    RatingDto rating();

    /**
     * 评分
     */
    void rate(RatingSubmit ratingSubmit);

}
