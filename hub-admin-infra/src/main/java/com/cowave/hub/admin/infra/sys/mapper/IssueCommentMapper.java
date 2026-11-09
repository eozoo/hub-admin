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
package com.cowave.hub.admin.infra.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cowave.hub.admin.domain.sys.entity.SysIssueComment;
import com.cowave.hub.admin.domain.sys.entity.dto.IssueCommentDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * @author shanhuiming
 */
@Mapper
public interface IssueCommentMapper extends BaseMapper<SysIssueComment> {

    /**
     * 评论列表
     */
    @Select("""
            SELECT c.*, u.user_name, u.user_avatar, reply.user_name AS reply_user_name, r.reaction_type
            FROM sys_issue_comment c
            JOIN sys_issue i ON i.issue_id = c.issue_id AND i.is_deleted = 0
            LEFT JOIN sys_user u ON u.user_id = c.user_id
            LEFT JOIN sys_user reply ON reply.user_id = c.reply_user_id
            LEFT JOIN sys_issue_reaction r ON r.target_type = 2 AND r.target_id = c.comment_id AND r.user_id = #{userId}
            WHERE c.issue_id = #{issueId}
            ORDER BY c.create_time, c.comment_id
            """)
    List<IssueCommentDto> queryCommentList(Long issueId, Integer userId);

    /**
     * 更新评论评价统计
     */
    @Update("""
            UPDATE sys_issue_comment SET like_count = like_count + #{likes}, dislike_count = dislike_count + #{dislikes}
            WHERE comment_id = #{commentId} AND is_deleted = 0 AND comment_type = 0
            """)
    int updateCommentCounts(Long commentId, int likes, int dislikes);
}
