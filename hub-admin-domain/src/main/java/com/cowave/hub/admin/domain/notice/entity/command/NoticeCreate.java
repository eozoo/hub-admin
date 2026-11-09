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
package com.cowave.hub.admin.domain.notice.entity.command;

import com.cowave.hub.admin.domain.notice.entity.SysNotice;
import com.cowave.hub.admin.domain.notice.entity.bo.NoticeTargetScope;
import com.cowave.hub.admin.domain.notice.enums.NoticePriority;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeCreate {

    /**
     * 消息标题
     */
    @NotBlank(message = "{admin.notice.title.null}")
    @Size(max = 255, message = "{admin.notice.title.length}")
    private String title;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 优先级
     */
    @NotNull(message = "{admin.notice.priority.null}")
    private NoticePriority noticePriority = NoticePriority.NORMAL;

    /**
     * 接收范围
     */
    @Valid
    @NotNull(message = "{admin.notice.targets.null}")
    private NoticeTargetScope targetScope = new NoticeTargetScope();

    /**
     * 关联附件id
     */
    @NotNull(message = "{admin.notice.attach.ids.null}")
    private Set<@NotNull @Positive Long> ownerAttachIds = Set.of();

    public SysNotice newNotice() {
        SysNotice notice = new SysNotice();
        fillNotice(notice);
        return notice;
    }

    public void fillNotice(SysNotice notice) {
        notice.setTitle(title.trim());
        notice.setContent(content);
        notice.setNoticePriority(noticePriority);
        notice.setTargetScope(targetScope);
    }
}
