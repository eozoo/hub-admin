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

import com.cowave.hub.admin.domain.notice.entity.SysNoticeTemplate;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.enums.NoticeContentFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.apache.commons.lang3.StringUtils;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeTemplateCreate {

    /**
     * 类型ID
     */
    @NotNull(message = "{admin.notice.type.id.null}")
    private Long typeId;

    /**
     * 渠道类型
     */
    @NotNull(message = "{admin.notice.channel.type.null}")
    private NoticeChannelType channelType;

    /**
     * 模板编码
     */
    @NotBlank(message = "{admin.notice.template.code.null}")
    private String templateCode;

    /**
     * 模板标题
     */
    private String title;

    /**
     * 模板正文
     */
    private String content;

    /**
     * 卡片按钮文字
     */
    private String buttonText;

    /**
     * 卡片跳转地址
     */
    private String buttonUrl;

    /**
     * 内容格式
     */
    @NotNull(message = "{admin.notice.content.format.null}")
    private NoticeContentFormat contentFormat = NoticeContentFormat.TEXT;

    public SysNoticeTemplate newTemplate() {
        SysNoticeTemplate template = new SysNoticeTemplate();
        template.setTypeId(typeId);
        template.setChannelType(channelType);
        template.setTemplateCode(templateCode.trim());
        template.setTitle(StringUtils.trimToNull(title));
        template.setContent(content);
        template.setContentFormat(contentFormat);
        if (contentFormat == NoticeContentFormat.CARD) {
            template.setButtonText(StringUtils.trimToNull(buttonText));
            template.setButtonUrl(StringUtils.trimToNull(buttonUrl));
        }
        return template;
    }
}
