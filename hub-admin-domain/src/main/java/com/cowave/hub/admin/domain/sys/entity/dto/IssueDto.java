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
package com.cowave.hub.admin.domain.sys.entity.dto;

import lombok.Getter;
import lombok.Setter;
import com.cowave.hub.admin.domain.sys.entity.SysIssue;
import com.cowave.hub.admin.domain.sys.enums.IssueReactionType;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class IssueDto extends SysIssue {

    /**
     * 提交人名称
     */
    private String userName;

    /**
     * 提交人头像
     */
    private String userAvatar;

    /**
     * 本人评价
     */
    private IssueReactionType reactionType;

    /**
     * 是否具有运营权限
     */
    private boolean operator;

    /**
     * 是否允许编辑和删除
     */
    private boolean editable;
}
