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
package com.cowave.hub.admin.domain.notice.entity.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.cowave.hub.admin.domain.notice.entity.dto.NoticeMsgDto;
import com.cowave.hub.admin.domain.notice.enums.NoticeSendStatus;
import com.cowave.hub.admin.domain.notice.enums.NoticeReadStatus;
import com.cowave.hub.admin.domain.notice.enums.NoticeRetryStatus;
import com.cowave.zoo.framework.support.excel.DateConverter;
import com.cowave.zoo.framework.support.excel.EnumValConverter;
import com.cowave.zoo.framework.support.excel.JsonConverter;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.Map;

/**
 * @author shanhuiming
 */
@Getter
@Setter
@ExcelIgnoreUnannotated
public class NoticeMessageExportVo {

    /**
     * 模板编码
     */
    @ExcelProperty(value = "模板编码")
    private String templateCode;

    /**
     * 消息标题
     */
    @ExcelProperty(value = "消息标题")
    private String title;

    /**
     * 消息内容
     */
    @ExcelProperty(value = "消息内容")
    private String content;

    /**
     * 短信参数
     */
    @ExcelProperty(value = "短信参数", converter = JsonConverter.class)
    private Map<String, Object> contentParams;

    /**
     * 接收目标
     */
    @ExcelProperty(value = "接收目标")
    private String recipient;

    /**
     * 接收人
     */
    @ExcelProperty(value = "接收人")
    private String userName;

    /**
     * 发送状态
     */
    @ExcelProperty(value = "发送状态", converter = EnumValConverter.class)
    private NoticeSendStatus status;

    /**
     * 阅读状态
     */
    @ExcelProperty(value = "阅读状态", converter = EnumValConverter.class)
    private NoticeReadStatus readStatus;

    /**
     * 阅读时间
     */
    @ExcelProperty(value = "阅读时间", converter = DateConverter.class)
    private Date readTime;

    /**
     * 重试状态
     */
    @ExcelProperty(value = "重试状态", converter = EnumValConverter.class)
    private NoticeRetryStatus retryStatus;

    /**
     * 已重试次数
     */
    @ExcelProperty(value = "已重试次数")
    private Integer retryCount;

    /**
     * 最大重试次数
     */
    @ExcelProperty(value = "最大重试次数")
    private Integer maxRetries;

    /**
     * 最近尝试时间
     */
    @ExcelProperty(value = "最近尝试时间", converter = DateConverter.class)
    private Date lastAttemptTime;

    /**
     * 下次重试时间
     */
    @ExcelProperty(value = "下次重试时间", converter = DateConverter.class)
    private Date nextRetryTime;

    /**
     * 失败原因
     */
    @ExcelProperty(value = "失败原因")
    private String errorMessage;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间", converter = DateConverter.class)
    private Date createTime;

    public static NoticeMessageExportVo fromMessage(NoticeMsgDto message) {
        NoticeMessageExportVo vo = new NoticeMessageExportVo();
        vo.templateCode = message.getTemplateCode();
        vo.title = message.getTitle();
        vo.content = message.getContent();
        vo.contentParams = message.getContentParams();
        vo.recipient = message.getRecipient();
        vo.userName = message.getUserName();
        vo.status = message.getStatus();
        vo.readStatus = message.getReadStatus();
        vo.readTime = message.getReadTime();
        vo.retryStatus = message.getRetryStatus();
        vo.retryCount = message.getRetryCount();
        vo.maxRetries = message.getMaxRetries();
        vo.lastAttemptTime = message.getLastAttemptTime();
        vo.nextRetryTime = message.getNextRetryTime();
        vo.errorMessage = message.getErrorMessage();
        vo.createTime = message.getCreateTime();
        return vo;
    }
}
