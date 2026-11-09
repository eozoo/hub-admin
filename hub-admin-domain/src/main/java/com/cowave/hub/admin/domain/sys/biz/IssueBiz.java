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
package com.cowave.hub.admin.domain.sys.biz;

import com.cowave.hub.admin.domain.sys.entity.SysIssueRating;
import com.cowave.hub.admin.domain.sys.entity.SysIssue;
import com.cowave.hub.admin.domain.sys.entity.SysIssueComment;
import com.cowave.hub.admin.domain.sys.entity.SysIssueReaction;
import com.cowave.hub.admin.domain.sys.enums.IssueStatus;

/**
 * @author shanhuiming
 */
public interface IssueBiz {

    /**
     * 新增
     */
    void add(SysIssue issue);

    /**
     * 修改
     */
    boolean update(SysIssue issue, Integer userId, boolean operator);

    /**
     * 删除
     */
    void delete(SysIssue issue, Integer userId, boolean operator);

    /**
     * 修改状态
     */
    void updateStatus(SysIssue issue, IssueStatus status, String remark, Integer userId);

    /**
     * 新增评论
     */
    void commentAdd(SysIssueComment comment, Long parentId);

    /**
     * 修改评论
     */
    boolean commentUpdate(SysIssueComment comment, Integer userId, boolean operator);

    /**
     * 删除评论
     */
    void commentDelete(SysIssueComment comment, Integer userId, boolean operator);

    /**
     * 评价
     */
    void react(SysIssueReaction reaction);

    /**
     * 评分
     */
    void rate(SysIssueRating rating);

}
