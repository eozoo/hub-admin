package com.cowave.hub.admin.domain.notice.entity.bo;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeMsg;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.enums.NoticeSendStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeDispatchResult {

    private List<RecipientResult> results = new ArrayList<>();

    public boolean isSuccess() {
        return results.stream().allMatch(result -> result.getStatus() == NoticeSendStatus.SUCCESS);
    }

    @Getter
    @Setter
    public static class RecipientResult {

        /**
         * 渠道类型
         */
        private NoticeChannelType channelType;

        /**
         * 用户id
         */
        private Integer userId;

        /**
         * 接收目标
         */
        private String recipient;

        /**
         * 发送状态
         */
        private NoticeSendStatus status;

        /**
         * 失败错误码
         */
        private String errorCode;

        /**
         * 失败提示
         */
        private String errorMessage;

        public static RecipientResult fromMessage(NoticeChannelType channelType, SysNoticeMsg noticeMsg) {
            RecipientResult result = new RecipientResult();
            result.setChannelType(channelType);
            result.setUserId(noticeMsg.getUserId());
            result.setRecipient(noticeMsg.getRecipient());
            result.setStatus(noticeMsg.getStatus());
            result.setErrorCode(noticeMsg.getErrorCode());
            result.setErrorMessage(noticeMsg.getErrorMessage());
            return result;
        }
    }
}
