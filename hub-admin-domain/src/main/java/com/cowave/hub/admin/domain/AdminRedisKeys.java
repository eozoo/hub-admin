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
package com.cowave.hub.admin.domain;

/**
 * @author shanhuiming
 */
public class AdminRedisKeys {

    /**
     * 验证码
     */
    public static final String AUTH_CAPTCHA = "hub-admin:auth:captcha:%s";

    /**
     * 注册邮箱验证码
     */
    public static final String AUTH_EMAIL_CAPTCHA = "hub-admin:auth:captcha:email:register:%s";

    /**
     * 邮箱验证码发送冷却
     */
    public static final String AUTH_EMAIL_COOLDOWN = "hub-admin:auth:captcha:email:cooldown:%s";

    /**
     * 邮箱验证码IP发送次数
     */
    public static final String AUTH_EMAIL_SENDS = "hub-admin:auth:captcha:email:sends:%s";

    /**
     * OAuth2授权code
     */
    public static final String OAUTH_CODE = "hub-admin:auth:oauth-code:%s";

    /**
     * 登录账号锁定
     */
    public static final String AUTH_LOCK = "hub-admin:auth:lock:%s";

    /**
     * 登录账号失败次数
     */
    public static final String AUTH_FAILS = "hub-admin:auth:fails:%s";

    /**
     * MFA一次性认证
     */
    public static final String AUTH_MFA = "hub-admin:auth:mfa:%s";

    /**
     * 账号绑定凭证
     */
    public static final String AUTH_EXTERNAL_REGISTER = "hub-admin:auth:register:%s";

    /**
     * 钉钉应用令牌
     */
    public static final String DINGTALK_APP_TOKEN = "hub-admin:platform:dingtalk:token:%s";

    /**
     * 企业微信应用令牌
     */
    public static final String WECHAT_APP_TOKEN = "hub-admin:platform:wechat:token:%s";

    /**
     * OAuth2授权state
     */
    public static final String AUTH_OAUTH_STATE = "hub-admin:auth:oauth-state:%s";

    /**
     * 登录用户绑定OAuth身份的授权state
     */
    public static final String AUTH_OAUTH_BIND_STATE = "hub-admin:auth:oauth-bind-state:%s";

    /**
     * Api令牌
     */
    public static final String AUTH_API = "hub-admin:auth:api:%s";

    /**
     * Api令牌最近访问
     */
    public static final String AUTH_API_CURRENT = "hub-admin:auth:api:current:%s";

    /**
     * 系统配置
     */
    public static final String CONFIG_KEY = "hub-admin:config";

    /**
     * 用户树
     */
    public static final String USER_DIAGRAM = "hub-admin:diagram:user";

    /**
     * 岗位树
     */
    public static final String POST_DIAGRAM = "hub-admin:diagram:post";

    /**
     * 部门树
     */
    public static final String DEPT_DIAGRAM = "hub-admin:diagram:dept";

    /**
     * 部门用户树
     */
    public static final String DEPT_USER_DIAGRAM = "hub-admin:diagram:dept-user";

    /**
     * 部门岗位树
     */
    public static final String DEPT_POST_DIAGRAM = "hub-admin:diagram:dept-post";

    /**
     * 字典
     */
    public static final String DICT_CODE = "hub-admin:dict:code";

    /**
     * 类型字典
     */
    public static final String DICT_TYPE = "hub-admin:dict:type";
}
