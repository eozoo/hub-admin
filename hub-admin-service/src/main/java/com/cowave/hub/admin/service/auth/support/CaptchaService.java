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
package com.cowave.hub.admin.service.auth.support;

import cn.hutool.core.util.IdUtil;
import com.cowave.hub.admin.domain.auth.entity.SysAuthProvider;
import com.cowave.hub.admin.domain.auth.entity.vo.CaptchaVo;
import com.cowave.hub.admin.domain.auth.repository.facade.SysAuthRepositoryFacade;
import com.cowave.hub.admin.domain.notice.entity.bo.NoticeDispatchResult;
import com.cowave.hub.admin.domain.notice.entity.bo.NoticeRecipientBo;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.sys.repository.facade.SysConfigRepositoryFacade;
import com.cowave.hub.admin.service.notice.support.NoticeDispatcher;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.framework.helper.redis.RedisHelper;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.http.client.asserts.HttpHintException;
import com.google.code.kaptcha.Producer;
import jakarta.annotation.Resource;
import javax.imageio.ImageIO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.FastByteArrayOutputStream;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.cowave.hub.admin.domain.AdminRedisKeys.AUTH_CAPTCHA;
import static com.cowave.hub.admin.domain.AdminRedisKeys.AUTH_EMAIL_CAPTCHA;
import static com.cowave.hub.admin.domain.AdminRedisKeys.AUTH_EMAIL_COOLDOWN;
import static com.cowave.hub.admin.domain.AdminRedisKeys.AUTH_EMAIL_SENDS;
import static com.cowave.hub.admin.domain.AdminRedisKeys.AUTH_OAUTH_STATE;
import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;
import static com.cowave.zoo.http.client.constants.HttpCode.INTERNAL_SERVER_ERROR;

/**
 * @author shanhuiming
 */
@RequiredArgsConstructor
@Service
public class CaptchaService {
    private static final Integer CAPTCHA_EXPIRATION = 3;
    private final RedisHelper redisHelper;
    private final NoticeDispatcher noticeDispatcher;
    private final SecureRandom random = new SecureRandom();
    private final SysAuthRepositoryFacade authRepositoryFacade;
    private final SysConfigRepositoryFacade configRepositoryFacade;

    @Resource(name = "captchaProducer")
    private Producer captchaProducer;

    @Resource(name = "captchaProducerMath")
    private Producer captchaProducerMath;

    public CaptchaVo captcha() throws IOException {
        boolean registerOnOff = configRepositoryFacade.queryConfigValue(null, "hub.registerOnOff");
        boolean captchaOnOff = configRepositoryFacade.queryConfigValue(null, "hub.captchaOnOff");
        if (!captchaOnOff) {
            return new CaptchaVo(registerOnOff, queryOauthUrls());
        }

        String captchaType = configRepositoryFacade.queryConfigValue(null, "hub.captchaType");
        Producer producer;
        if ("math".equals(captchaType)) {
            producer = captchaProducerMath;
        } else if ("char".equals(captchaType)) {
            producer = captchaProducer;
        } else {
            throw new HttpHintException(INTERNAL_SERVER_ERROR, "{admin.captcha.type.invalid}");
        }
        // 配置有效后再生成图片、写入验证码。
        Map<String, String> oauthUrls = queryOauthUrls();
        String uuid = IdUtil.randomUUID();
        String text = producer.createText();
        String code = text;
        if ("math".equals(captchaType)) {
            code = text.substring(text.lastIndexOf("@") + 1);
            text = text.substring(0, text.lastIndexOf("@"));
        }
        BufferedImage image = producer.createImage(text);
        redisHelper.putExpire(AUTH_CAPTCHA.formatted(uuid), code, CAPTCHA_EXPIRATION, TimeUnit.MINUTES);
        FastByteArrayOutputStream os = new FastByteArrayOutputStream();
        ImageIO.write(image, "jpg", os);
        return new CaptchaVo(uuid, Base64.getEncoder().encodeToString(os.toByteArray()), true, registerOnOff, oauthUrls);
    }

    public void validCaptcha(String captchaId, String captcha){
        boolean captchaOnOff = configRepositoryFacade.queryConfigValue(null, "hub.captchaOnOff");
        if(captchaOnOff){
            String stub = redisHelper.getValueAndDelete(AUTH_CAPTCHA.formatted(captchaId));
            HttpAsserts.notNull(stub, BAD_REQUEST, "{admin.captcha.expired}");
            HttpAsserts.equals(stub, captcha, BAD_REQUEST, "{admin.captcha.failed}");
        }
    }

    public void captchaEmail(String email) {
        // 邮箱验证码IP限流
        String sendsKey = AUTH_EMAIL_SENDS.formatted(Access.accessIp());
        Long sends = redisHelper.incrementValue(sendsKey, 1);
        if (sends == 1) {
            redisHelper.expire(sendsKey, 10, TimeUnit.MINUTES);
        }
        HttpAsserts.isTrue(sends <= 10, BAD_REQUEST, "{admin.captcha.email.rate.limit}");
        // 邮箱发送频率限制，避免重复点击
        String cooldownKey = AUTH_EMAIL_COOLDOWN.formatted(email);
        Boolean putted = redisHelper.putExpireIfAbsent(cooldownKey, "-", 60, TimeUnit.SECONDS);
        HttpAsserts.isTrue(putted, BAD_REQUEST, "{admin.captcha.email.cooldown}");
        // 获取验证码模板，发送成功后暂存验证码
        int code = (random.nextInt(9) + 1) * 100000 + random.nextInt(100000);
        try {
            NoticeDispatchResult dispatchResult = noticeDispatcher.dispatch(
                    1, "register_captcha",
                    NoticeChannelType.EMAIL, "register_captcha_email",
                    Set.of(NoticeRecipientBo.fromEmail(email)),
                    Map.of("code", String.valueOf(code), "minutes", CAPTCHA_EXPIRATION));
            HttpAsserts.isTrue(dispatchResult.isSuccess(), INTERNAL_SERVER_ERROR, "{admin.notice.send.failed}");
            redisHelper.putExpire(AUTH_EMAIL_CAPTCHA.formatted(email), String.valueOf(code), CAPTCHA_EXPIRATION, TimeUnit.MINUTES);
        } catch (RuntimeException e) {
            // 如果发送失败，就不用限制频率了
            redisHelper.delete(cooldownKey);
            throw e;
        }
    }

    public void validEmail(String email, String captcha){
        String stub = redisHelper.getValueAndDelete(AUTH_EMAIL_CAPTCHA.formatted(email));
        HttpAsserts.notNull(stub, BAD_REQUEST, "{admin.captcha.expired}");
        HttpAsserts.equals(stub, captcha, BAD_REQUEST, "{admin.captcha.failed}");
    }

    private Map<String, String> queryOauthUrls() {
        Map<String, String> oauthUrls = new LinkedHashMap<>();
        for (SysAuthProvider provider : authRepositoryFacade.queryEnabledOauthProviders()) {
            if (StringUtils.isAnyBlank(provider.getAuthUrl(), provider.getClientId(),
                    provider.getRedirectUrl(), provider.getResponseType())) {
                continue;
            }
            String state = UUID.randomUUID().toString();
            String authUrl = provider.buildAuthorizeUrl(state);
            redisHelper.putExpire(AUTH_OAUTH_STATE.formatted(state), provider.getProviderId(), 10, TimeUnit.MINUTES);
            oauthUrls.put(provider.getProviderCode().getVal(), authUrl);
        }
        return oauthUrls;
    }
}
