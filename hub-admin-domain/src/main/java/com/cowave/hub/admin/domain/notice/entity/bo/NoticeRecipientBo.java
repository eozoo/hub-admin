package com.cowave.hub.admin.domain.notice.entity.bo;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * @author shanhuiming
 */
@Getter
@Setter
@EqualsAndHashCode
public class NoticeRecipientBo {

    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 接收邮箱
     */
    private String email;

    /**
     * 个人模板变量
     */
    private Map<String, Object> variables = Map.of();

    public static NoticeRecipientBo fromEmail(String email) {
        NoticeRecipientBo recipient = new NoticeRecipientBo();
        recipient.setEmail(email);
        return recipient;
    }
}
