package com.cowave.hub.admin.domain.auth.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.cowave.zoo.tools.EnumVal;
import com.cowave.zoo.http.client.asserts.HttpException;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Getter
@RequiredArgsConstructor
public enum ProviderCode implements EnumVal<String> {

    /**
     * LDAP
     */
    LDAP("ldap"),

    /**
     * GitLab
     */
    GITLAB("gitlab"),

    /**
     * GitHub
     */
    GITHUB("github"),

    /**
     * 企业微信
     */
    WECHAT("wechat"),

    /**
     * 钉钉
     */
    DINGTALK("dingtalk"),

    /**
     * QQ
     */
    QQ("qq"),

    /**
     * 哔哩哔哩
     */
    BILIBILI("bilibili"),

    /**
     * 控维
     */
    COWAVE("cowave"),

    /**
     * 邮箱入口
     */
    EMAIL("email");

    @EnumValue
    @JsonValue
    private final String val;

    public static ProviderCode of(String code) {
        for (ProviderCode providerCode : values()) {
            if (providerCode.getVal().equals(code)) {
                return providerCode;
            }
        }
        throw new HttpException(BAD_REQUEST, "{admin.auth.provider.unsupported}");
    }
}
