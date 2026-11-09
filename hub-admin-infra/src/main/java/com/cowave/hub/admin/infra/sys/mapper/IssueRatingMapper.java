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
import com.cowave.hub.admin.domain.sys.entity.SysIssueRating;
import com.cowave.hub.admin.domain.sys.entity.dto.RatingDto;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * @author shanhuiming
 */
@Mapper
public interface IssueRatingMapper extends BaseMapper<SysIssueRating> {

    /**
     * 评分统计
     */
    @Select("""
            SELECT ROUND(AVG(score), 1) AS average_score, COUNT(*) AS score_count,
                   MAX(CASE WHEN user_id = #{userId} THEN score END) AS my_score
            FROM sys_issue_rating
            """)
    RatingDto queryRating(Integer userId);

    /**
     * 评分
     */
    @Insert("""
            INSERT INTO sys_issue_rating(user_id, score, create_by, create_time, update_by, update_time)
            VALUES(#{userId}, #{score}, #{createBy}, #{createTime}, #{updateBy}, #{updateTime})
            ON CONFLICT(user_id) DO UPDATE SET score = EXCLUDED.score,
                update_by = EXCLUDED.update_by, update_time = EXCLUDED.update_time
            """)
    int rate(SysIssueRating rating);
}
