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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysIssue;
import com.cowave.hub.admin.domain.sys.entity.dto.IssueDto;
import com.cowave.hub.admin.domain.sys.entity.query.IssueQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * @author shanhuiming
 */
@Mapper
public interface IssueMapper extends BaseMapper<SysIssue> {

    /**
     * 列表
     */
    @Select("""
            <script>
            SELECT i.*, u.user_name, u.user_avatar
            FROM sys_issue i
            LEFT JOIN sys_user u ON u.user_id = i.user_id
            WHERE i.is_deleted = 0
            <if test="query.keyword != null and query.keyword != ''">AND i.title ILIKE CONCAT('%', #{query.keyword}, '%')</if>
            <if test="query.issueType != null">AND i.issue_type = #{query.issueType}</if>
            <if test="query.status != null">AND i.status = #{query.status}</if>
            <if test="query.mine == true">AND i.user_id = #{userId}</if>
            ORDER BY i.create_time DESC, i.issue_id DESC
            </script>
            """)
    Page<IssueDto> queryList(Page<IssueDto> page, IssueQuery query, Integer userId);

    /**
     * 详情
     */
    @Select("""
            SELECT i.*, u.user_name, u.user_avatar, r.reaction_type
            FROM sys_issue i
            LEFT JOIN sys_user u ON u.user_id = i.user_id
            LEFT JOIN sys_issue_reaction r ON r.target_type = 1 AND r.target_id = i.issue_id AND r.user_id = #{userId}
            WHERE i.issue_id = #{id} AND i.is_deleted = 0
            """)
    IssueDto queryInfo(Long id, Integer userId);

    /**
     * 更新问题统计
     */
    @Update("""
            UPDATE sys_issue SET comment_count = comment_count + #{comments},
                like_count = like_count + #{likes}, dislike_count = dislike_count + #{dislikes}
            WHERE issue_id = #{issueId} AND is_deleted = 0
            """)
    int updateCounts(Long issueId, int comments, int likes, int dislikes);
}
