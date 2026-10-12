package com.cowave.hub.admin.infra.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cowave.hub.admin.domain.sys.entity.SysIssueRating;
import com.cowave.hub.admin.domain.sys.entity.pto.RatingPto;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * @author shanhuiming
 */
@Mapper
public interface SysIssueRatingMapper extends BaseMapper<SysIssueRating> {

    /**
     * 评分统计
     */
    @Select("""
            SELECT ROUND(AVG(score), 1) AS average_score, COUNT(*) AS score_count,
                   MAX(CASE WHEN user_id = #{userId} THEN score END) AS my_score
            FROM sys_issue_rating
            """)
    RatingPto queryRating(Integer userId);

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
