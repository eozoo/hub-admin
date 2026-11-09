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
package com.cowave.hub.admin.domain.sys.repository.facade;

import com.cowave.hub.admin.domain.sys.entity.dto.RatingDto;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysIssue;
import com.cowave.hub.admin.domain.sys.entity.SysIssueComment;
import com.cowave.hub.admin.domain.sys.entity.SysIssueReaction;
import com.cowave.hub.admin.domain.sys.entity.dto.IssueCommentDto;
import com.cowave.hub.admin.domain.sys.entity.dto.IssueDto;
import com.cowave.hub.admin.domain.sys.entity.query.IssueQuery;
import com.cowave.hub.admin.domain.sys.enums.IssueReactionTarget;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface IssueRepositoryFacade {

    /**
     * 列表
     */
    Page<IssueDto> queryList(IssueQuery query, Integer userId, long pageIndex, long pageSize);

    /**
     * 详情
     */
    IssueDto queryInfo(Long id, Integer userId);

    /**
     * 评论列表
     */
    List<IssueCommentDto> queryCommentList(Long issueId, Integer userId);

    /**
     * id查询
     */
    SysIssue queryById(Long id);

    /**
     * 评论查询
     */
    SysIssueComment queryCommentById(Long id);

    /**
     * 本人评价
     */
    SysIssueReaction queryReaction(IssueReactionTarget targetType, Long targetId, Integer userId);

    /**
     * 评分统计
     */
    RatingDto queryRating(Integer userId);

}
