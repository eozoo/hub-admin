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
package com.cowave.hub.admin.domain.notice.entity.bo;

import com.cowave.hub.admin.domain.notice.entity.SysNotice;
import com.cowave.hub.admin.domain.auth.entity.SysAuthProvider;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeMsg;
import com.cowave.hub.admin.domain.notice.enums.NoticeContentFormat;
import com.cowave.hub.admin.domain.notice.enums.NoticeRecipientType;
import cn.hutool.http.HtmlUtil;
import com.cowave.hub.admin.domain.notice.enums.SmsProvider;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeSendBo {

    /**
     * 租户id
     */
    private Integer tenantId;

    /**
     * 渠道配置
     */
    private Map<String, Object> config;

    /**
     * 企业认证方配置
     */
    private SysAuthProvider authProvider;

    /**
     * 外部接收地址
     */
    private String recipient;

    /**
     * 接收目标类型
     */
    private NoticeRecipientType recipientType;

    /**
     * 接收用户id
     */
    private List<Integer> userIds;

    /**
     * 消息标题
     */
    private String title;

    /**
     * 消息内容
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
     * 实际发送的参数快照，如短信模板变量
     */
    private Map<String, Object> contentParams;

    /**
     * 内容格式
     */
    private NoticeContentFormat contentFormat;

    /**
     * 短信服务商
     */
    private SmsProvider smsProvider;

    /**
     * 云平台短信模板id
     */
    private String smsTemplateId;

    public String plainContent() {
        if (contentFormat != NoticeContentFormat.HTML && contentFormat != NoticeContentFormat.RICH_TEXT) {
            return content;
        }
        String text = HtmlUtil.removeHtmlTag(content, true, "script", "style");
        text = text.replaceAll("(?i)<br\\s*/?>|</p>|</div>|</li>", "\n");
        return HtmlUtil.unescape(HtmlUtil.cleanHtmlTag(text)).strip();
    }

    public static NoticeSendBo fromNotice(SysNotice notice, Map<String, Object> config, String recipient, List<Integer> userIds) {
        NoticeSendBo sendBo = new NoticeSendBo();
        sendBo.setTenantId(notice.getTenantId());
        sendBo.setConfig(config);
        sendBo.setRecipient(recipient);
        sendBo.setUserIds(userIds);
        sendBo.setTitle(notice.getTitle());
        sendBo.setContent(notice.getContent());
        sendBo.setButtonText(notice.getButtonText());
        sendBo.setButtonUrl(notice.getButtonUrl());
        sendBo.setContentParams(notice.getContentParams());
        sendBo.setSmsProvider(notice.getSmsProvider());
        sendBo.setSmsTemplateId(notice.getSmsTemplateId());
        sendBo.setContentFormat(notice.getContentFormat());
        return sendBo;
    }

    public static NoticeSendBo fromMessage(SysNotice notice, SysNoticeMsg noticeMsg, Map<String, Object> config) {
        NoticeSendBo sendBo = fromNotice(notice, config, noticeMsg.getRecipient(),
                noticeMsg.getUserId() == null ? List.of() : List.of(noticeMsg.getUserId()));
        sendBo.setRecipientType(noticeMsg.getRecipientType());
        return sendBo;
    }

}
