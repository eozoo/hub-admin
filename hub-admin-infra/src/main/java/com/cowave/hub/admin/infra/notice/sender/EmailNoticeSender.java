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
package com.cowave.hub.admin.infra.notice.sender;

import com.cowave.hub.admin.domain.notice.entity.bo.NoticeSendBo;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.enums.NoticeContentFormat;
import com.cowave.hub.admin.domain.notice.sender.NoticeChannelSender;
import jakarta.mail.MessagingException;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Properties;

/**
 * @author shanhuiming
 */
@Component
public class EmailNoticeSender implements NoticeChannelSender {

    @Override
    public NoticeChannelType channelType() {
        return NoticeChannelType.EMAIL;
    }

    @Override
    public void send(NoticeSendBo sendBo) {
        Map<String, Object> config = sendBo.getConfig();
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setDefaultEncoding(StandardCharsets.UTF_8.name());
        mailSender.setHost((String) config.get("host"));
        mailSender.setPort(((Number) config.get("port")).intValue());
        mailSender.setUsername((String) config.get("username"));
        mailSender.setPassword((String) config.get("password"));
        // 安全模式配置
        Properties properties = mailSender.getJavaMailProperties();
        properties.setProperty("mail.smtp.auth", "true");
        String security = (String) config.get("security");
        properties.setProperty("mail.smtp.ssl.enable", String.valueOf("ssl".equals(security)));
        properties.setProperty("mail.smtp.starttls.enable", String.valueOf("starttls".equals(security)));
        properties.setProperty("mail.smtp.starttls.required", String.valueOf("starttls".equals(security)));
        properties.setProperty("mail.smtp.connectiontimeout", "10000");
        properties.setProperty("mail.smtp.timeout", "10000");
        properties.setProperty("mail.smtp.writetimeout", "10000");
        // HTML模板/富文本
        if (sendBo.getContentFormat() == NoticeContentFormat.HTML
                || sendBo.getContentFormat() == NoticeContentFormat.RICH_TEXT) {
            try {
                MimeMessageHelper message = new MimeMessageHelper(mailSender.createMimeMessage(), StandardCharsets.UTF_8.name());
                message.setFrom((String) config.get("from"));
                message.setTo(sendBo.getRecipient());
                message.setSubject(sendBo.getTitle());
                message.setText(sendBo.getContent(), true);
                mailSender.send(message.getMimeMessage());
                return;
            } catch (MessagingException exception) {
                throw new MailPreparationException(exception);
            }
        }
        // 纯文本
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom((String) config.get("from"));
        message.setTo(sendBo.getRecipient());
        message.setSubject(sendBo.getTitle());
        message.setText(sendBo.getContent());
        mailSender.send(message);
    }
}
