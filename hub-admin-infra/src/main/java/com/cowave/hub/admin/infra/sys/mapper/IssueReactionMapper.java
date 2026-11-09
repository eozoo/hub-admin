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
import com.cowave.hub.admin.domain.sys.entity.SysIssueReaction;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author shanhuiming
 */
@Mapper
public interface IssueReactionMapper extends BaseMapper<SysIssueReaction> {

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
