package com.cowave.hub.admin.infra.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cowave.hub.admin.domain.sys.entity.SysIssueReaction;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author shanhuiming
 */
@Mapper
public interface SysIssueReactionMapper extends BaseMapper<SysIssueReaction> {

    /**
     * 新增评价
     */
    @Insert("""
            INSERT INTO sys_issue_reaction(issue_id, target_type, target_id, user_id, reaction_type,
                create_by, create_time, update_by, update_time)
            VALUES(#{issueId}, #{targetType}, #{targetId}, #{userId}, #{reactionType},
                #{createBy}, #{createTime}, #{updateBy}, #{updateTime})
            ON CONFLICT(target_type, target_id, user_id) DO NOTHING
            """)
    int insertReaction(SysIssueReaction reaction);
}
