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
package com.cowave.hub.admin.service.notice.support;

import com.cowave.hub.admin.domain.auth.entity.SysAuthProvider;
import com.cowave.hub.admin.domain.auth.entity.SysAuthIdentity;
import com.cowave.hub.admin.domain.auth.enums.ProviderCode;
import com.cowave.hub.admin.domain.auth.repository.facade.AuthRepositoryFacade;
import com.cowave.hub.admin.domain.notice.enums.NoticeRecipientType;
import com.cowave.hub.admin.domain.notice.biz.NoticeBiz;
import com.cowave.hub.admin.domain.notice.entity.SysNotice;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeChannel;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeMsg;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTemplate;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTypeChannel;
import com.cowave.hub.admin.domain.notice.entity.bo.NoticeDispatchBo;
import com.cowave.hub.admin.domain.notice.entity.bo.NoticeDispatchResult;
import com.cowave.hub.admin.domain.notice.entity.bo.NoticeRecipientBo;
import com.cowave.hub.admin.domain.notice.entity.bo.NoticeSendBo;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.enums.NoticeContentFormat;
import com.cowave.hub.flow.rpc.proto.enums.FlowNoticeEventType;
import com.cowave.hub.admin.domain.notice.enums.NoticeRecordMode;
import com.cowave.hub.admin.domain.notice.enums.NoticeRetryStatus;
import com.cowave.hub.admin.domain.notice.enums.NoticeSendStatus;
import com.cowave.hub.admin.domain.notice.enums.NoticeStatus;
import com.cowave.hub.admin.domain.notice.repository.facade.NoticeChannelRepositoryFacade;
import com.cowave.hub.admin.domain.notice.repository.facade.NoticeRepositoryFacade;
import com.cowave.hub.admin.domain.notice.repository.facade.NoticeTemplateRepositoryFacade;
import com.cowave.hub.admin.domain.notice.repository.facade.NoticeTypeRepositoryFacade;
import com.cowave.hub.admin.domain.notice.sender.NoticeChannelSender;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import com.cowave.hub.admin.domain.rbac.repository.facade.UserRepositoryFacade;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.util.HtmlUtils;
import com.cowave.zoo.http.client.asserts.I18Messages;
import com.cowave.zoo.tools.Collections;
import com.cowave.hub.admin.domain.notice.enums.SmsProvider;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.Date;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;
import static java.util.Collections.singletonMap;

/**
 * @author shanhuiming
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NoticeDispatcher {
    private static final Pattern VARIABLE = Pattern.compile("\\$\\{([^{}]+)}");
    private final NoticeTypeRepositoryFacade typeRepositoryFacade;
    private final NoticeChannelRepositoryFacade channelRepositoryFacade;
    private final NoticeTemplateRepositoryFacade templateRepositoryFacade;
    private final NoticeBiz noticeBiz;
    private final NoticeRepositoryFacade noticeRepositoryFacade;
    private final UserRepositoryFacade userRepositoryFacade;
    private final AuthRepositoryFacade authRepositoryFacade;
    private final List<NoticeChannelSender> channelSenders;
    private final PlatformTransactionManager transactionManager;

    /**
     * 指定单个渠道和模板发送，接收目标仍支持多人
     *
     * @param tenantId 租户id
     * @param typeCode 类型编码
     * @param channelType 发送渠道
     * @param templateCode 模板编码
     * @param recipients 接收目标，群渠道发送时可为空集合
     * @param variables 共用模板变量，接收者的同名变量优先
     */
    public NoticeDispatchResult dispatch(Integer tenantId, String typeCode, NoticeChannelType channelType,
                                         String templateCode, Set<NoticeRecipientBo> recipients, Map<String, Object> variables) {
        NoticeDispatchBo dispatchBo = new NoticeDispatchBo();
        dispatchBo.setTenantId(tenantId);
        dispatchBo.setTypeCode(typeCode);
        dispatchBo.setChannelTemplate(singletonMap(channelType, templateCode));
        dispatchBo.setRecipients(recipients);
        dispatchBo.setVariables(variables);
        return dispatch(dispatchBo);
    }

    /**
     * 同步批量发送，返回各渠道和接收目标的结果，单个发送失败不终止其他目标
     */
    public NoticeDispatchResult dispatch(NoticeDispatchBo dispatchBo) {
        HttpAsserts.notNull(dispatchBo.getTenantId(), BAD_REQUEST, "{admin.notice.tenant.null}");
        HttpAsserts.notBlank(dispatchBo.getTypeCode(), BAD_REQUEST, "{admin.notice.type.code.null}");
        // 渠道&模板
        Map<NoticeChannelType, String> channelTemplate = dispatchBo.getChannelTemplate();
        HttpAsserts.notEmpty(channelTemplate, BAD_REQUEST, "{admin.notice.channel.type.null}");
        // 模板用户id
        Set<Integer> userIds = new LinkedHashSet<>();
        for (NoticeRecipientBo recipient : dispatchBo.getRecipients()) {
            // 用户id和邮箱不能同时为空
            HttpAsserts.isTrue(recipient.getUserId() != null || StringUtils.isNotBlank(recipient.getEmail()),
                    BAD_REQUEST, "{admin.notice.recipient.invalid}");
            // 系统内发送需要指定用户id
            if (channelTemplate.containsKey(NoticeChannelType.SYSTEM)) {
                HttpAsserts.notNull(recipient.getUserId(), BAD_REQUEST, "{admin.notice.recipient.invalid}");
            }
            if (recipient.getUserId() != null) {
                userIds.add(recipient.getUserId());
            }
        }

        // 渠道发送
        Map<NoticeChannelType, NoticeChannelSender> typeChannelMap = new EnumMap<>(NoticeChannelType.class);
        for (NoticeChannelType channelType : channelTemplate.keySet()) {
            // 渠道模板
            HttpAsserts.notBlank(channelTemplate.get(channelType), BAD_REQUEST, "{admin.notice.template.code.null}");
            // 渠道发送实现
            NoticeChannelSender channelSender = channelSenders.stream().filter(
                    item -> item.channelType() == channelType).findFirst().orElseThrow();
            typeChannelMap.put(channelType, channelSender);
        }

        Integer tenantId = dispatchBo.getTenantId();
        // 消息接收人
        Map<Integer, SysUser> userMap = new LinkedHashMap<>();
        // 相同渠道，相同内容的一批接收目标及其发送配置
        List<SameContentBatch> batchesToSend = new ArrayList<>();
        // 类型检查
        SysNoticeType noticeType = typeRepositoryFacade.queryByCode(tenantId, dispatchBo.getTypeCode());
        HttpAsserts.notNull(noticeType, BAD_REQUEST, "{admin.notice.type.not.exist}");
        HttpAsserts.equals(EnableStatus.ENABLE, noticeType.getStatus(), BAD_REQUEST, "{admin.notice.type.disabled}");
        for (NoticeChannelType channelType : channelTemplate.keySet()) {
            // 渠道检查
            SysNoticeChannel noticeChannel = channelRepositoryFacade.queryByType(tenantId, noticeType.getTypeId(), channelType);
            HttpAsserts.notNull(noticeChannel, BAD_REQUEST, "{admin.notice.channel.not.exist}");
            HttpAsserts.equals(EnableStatus.ENABLE, noticeChannel.getStatus(), BAD_REQUEST, "{admin.notice.channel.disabled}");
            // 短信直接使用云平台编码，其他渠道读取本地模板。
            SysNoticeTemplate noticeTemplate = null;
            if (channelType != NoticeChannelType.SMS) {
                noticeTemplate = templateRepositoryFacade.queryEnabledByCode(
                        tenantId, noticeType.getTypeId(), channelType, channelTemplate.get(channelType));
                HttpAsserts.notNull(noticeTemplate, BAD_REQUEST, "{admin.notice.template.enabled.null}");
            }
            // 渠道发送策略
            SysNoticeTypeChannel policy = channelRepositoryFacade.queryPolicy(tenantId, noticeType.getTypeId(), channelType);
            Map<String, Object> config = noticeChannel.getConfigJson() == null ? Map.of() : noticeChannel.getConfigJson();

            // 群消息只发送一次
            if (noticeChannel.isGroup()) {
                String buttonText = null;
                String buttonUrl = null;
                if (noticeTemplate.getContentFormat() == NoticeContentFormat.CARD) {
                    buttonText = render(noticeTemplate.getButtonText(), dispatchBo.getVariables());
                    buttonUrl = render(noticeTemplate.getButtonUrl(), dispatchBo.getVariables());
                }
                RenderedContent content = new RenderedContent(
                        render(noticeTemplate.getTitle(), dispatchBo.getVariables()),
                        render(noticeTemplate.getContent(), dispatchBo.getVariables()),
                        Map.of(), buttonText, buttonUrl);
                SysNotice notice = newNotice(tenantId, noticeType.getTypeId(), noticeTemplate, content);
                // 组装并发送群聊消息
                SysNoticeMsg noticeMsg = new SysNoticeMsg();
                noticeMsg.setRecipientType(NoticeRecipientType.WEBHOOK);
                noticeMsg.setRecipient(StringUtils.trimToNull((String) config.get("webhook")));
                if (noticeMsg.getRecipient() == null) {
                    noticeMsg.setStatus(NoticeSendStatus.FAILURE);
                    noticeMsg.setErrorCode("invalid");
                    noticeMsg.setErrorMessage(I18Messages.msg("admin.notice.recipient.invalid"));
                }
                SameContentBatch batch = new SameContentBatch(notice, typeChannelMap.get(channelType), policy, config, null);
                batch.recipientRecords.put("webhook", noticeMsg);
                batchesToSend.add(batch);
                continue;
            }

            // 初始化接收人信息，渠道共用
            HttpAsserts.notEmpty(dispatchBo.getRecipients(), BAD_REQUEST, "{admin.notice.recipient.null}");
            if (!userIds.isEmpty() && userMap.isEmpty()) {
                for (SysUser user : userRepositoryFacade.queryAccountContactsByIds(tenantId == 1 ? null : tenantId, new ArrayList<>(userIds))) {
                    userMap.put(user.getUserId(), user);
                }
                HttpAsserts.equals(userIds.size(), userMap.size(), BAD_REQUEST, "{admin.notice.recipient.user.invalid}");
            }

            // 接收人的企业成员信息
            Map<Integer, String> memberMap = Map.of();
            SysAuthProvider authProvider = null;
            if (channelType == NoticeChannelType.DINGTALK || channelType == NoticeChannelType.WECHAT) {
                ProviderCode providerCode = channelType == NoticeChannelType.DINGTALK ? ProviderCode.DINGTALK : ProviderCode.WECHAT;
                authProvider = authRepositoryFacade.queryOauthProviderByCode(providerCode);
                HttpAsserts.isTrue(authProvider != null && authProvider.getStatus() == EnableStatus.ENABLE,
                        BAD_REQUEST, "{admin.auth.provider.unavailable}");
                memberMap = queryMemberIds(authProvider, new ArrayList<>(userIds));
            }

            // 接收类型
            NoticeRecipientType recipientType = NoticeRecipientType.USER;
            if (channelType == NoticeChannelType.EMAIL || channelType == NoticeChannelType.SMS) {
                recipientType = NoticeRecipientType.ADDRESS;
            }
            String missingAddressKey = switch (channelType) {
                case EMAIL -> "admin.notice.recipient.email.missing";
                case SMS -> "admin.notice.recipient.phone.missing";
                case DINGTALK -> "admin.notice.recipient.dingtalk.unbound";
                case WECHAT -> "admin.notice.recipient.wechat.unbound";
                case SYSTEM -> "admin.notice.recipient.invalid";
            };

            // 按发送内容分组<SysNotice, SysNoticeMsg>
            Map<RenderedContent, SameContentBatch> contentBatches = new LinkedHashMap<>();
            for (NoticeRecipientBo recipient : dispatchBo.getRecipients()) {
                SysUser user = userMap.get(recipient.getUserId());
                // 目标用户的接收地址
                String address = switch (channelType) {
                    case SYSTEM -> String.valueOf(recipient.getUserId());
                    case EMAIL -> user == null ? recipient.getEmail() : user.getUserEmail();
                    case SMS -> user == null ? null : user.getUserPhone();
                    case DINGTALK, WECHAT -> recipient.getUserId() == null ? null : memberMap.get(recipient.getUserId());
                };
                address = StringUtils.trimToNull(address);
                // 消息记录
                SysNoticeMsg noticeMsg = new SysNoticeMsg();
                noticeMsg.setRecipient(address);
                noticeMsg.setRecipientType(recipientType);
                noticeMsg.setUserId(recipient.getUserId());
                if (user != null) {
                    noticeMsg.setUserName(user.getUserName());
                }
                if (address == null) {
                    noticeMsg.setStatus(NoticeSendStatus.FAILURE);
                    noticeMsg.setErrorCode(missingAddressKey.substring("admin.notice.recipient.".length()));
                    noticeMsg.setErrorMessage(I18Messages.msg(missingAddressKey));
                }

                // 模板变量，个人变量覆盖公共变量
                Map<String, Object> variables = dispatchBo.getVariables();
                if (!recipient.getVariables().isEmpty()) {
                    variables = new LinkedHashMap<>(variables);
                    variables.putAll(recipient.getVariables());
                }

                // 消息内容，短信参数直接由云端处理
                RenderedContent content;
                if (channelType == NoticeChannelType.SMS) {
                    content = new RenderedContent(channelTemplate.get(channelType), "", variables, null, null);
                } else {
                    String buttonText = null;
                    String buttonUrl = null;
                    if (noticeTemplate.getContentFormat() == NoticeContentFormat.CARD) {
                        buttonText = render(noticeTemplate.getButtonText(), variables);
                        buttonUrl = render(noticeTemplate.getButtonUrl(), variables);
                    }
                    content = new RenderedContent(
                            render(noticeTemplate.getTitle(), variables),
                            render(noticeTemplate.getContent(), variables),
                            Map.of(), buttonText, buttonUrl);
                }

                // 消息分组
                SameContentBatch batch = contentBatches.get(content);
                if (batch == null) {
                    SysNotice notice;
                    if (channelType == NoticeChannelType.SMS) {
                        // 保存云模板编码和变量快照，重试沿用原内容
                        notice = new SysNotice();
                        notice.setTenantId(tenantId);
                        notice.setTypeId(noticeType.getTypeId());
                        notice.setChannelType(channelType);
                        notice.setTitle(content.title());
                        notice.setContentFormat(NoticeContentFormat.TEXT);
                        notice.setContentParams(variables);
                        notice.setSmsTemplateId(channelTemplate.get(channelType));
                        notice.setSmsProvider(SmsProvider.valueOf(((String) config.get("provider")).toUpperCase(Locale.ROOT)));
                        notice.setNoticeStatus(NoticeStatus.PUBLISHED);
                        notice.setCommentEnabled(EnableStatus.DISABLE);
                        notice.setSenderName("system");
                        notice.setCreateBy("system");
                        notice.setUpdateBy("system");
                    } else {
                        notice = newNotice(tenantId, noticeType.getTypeId(), noticeTemplate, content);
                    }
                    batch = new SameContentBatch(notice, typeChannelMap.get(channelType), policy, config, authProvider);
                    contentBatches.put(content, batch);
                }

                // batch消息中的接收人去重
                String key;
                if (recipient.getUserId() != null) {
                    key = "user:" + recipient.getUserId();
                } else {
                    key = "address:" + StringUtils.defaultIfBlank(address, recipient.getEmail());
                }
                batch.recipientRecords.putIfAbsent(key, noticeMsg);
            }
            batchesToSend.addAll(contentBatches.values());
        }

        // 分批发送，按渠道策略保存结果和后续重试信息
        NoticeDispatchResult result = new NoticeDispatchResult();
        for (SameContentBatch batch : batchesToSend) {
            SysNotice notice = batch.notice;
            Date now = new Date();
            notice.setPublishTime(now);
            notice.setCreateTime(now);
            notice.setUpdateTime(now);
            // 系统内发送则保留记录recordMode且不重试retryEnabled，外部渠道根据投递策略
            boolean system = notice.getChannelType() == NoticeChannelType.SYSTEM;
            NoticeRecordMode recordMode = NoticeRecordMode.NONE;
            if (system) {
                recordMode = NoticeRecordMode.ALL;
            } else if (batch.policy != null) {
                recordMode = batch.policy.getRecordMode();
            }
            boolean retryEnabled = !system && batch.policy != null
                    && batch.policy.getRetryEnabled();
            // 补充发送信息
            for (SysNoticeMsg noticeMsg : batch.recipientRecords.values()) {
                noticeMsg.setCreateTime(now);
                noticeMsg.setUpdateTime(now);
                noticeMsg.setLastAttemptTime(now);
                if (system) {
                    noticeMsg.setStatus(NoticeSendStatus.SUCCESS);
                }
                noticeMsg.setRecordMode(recordMode);
                if (!system && batch.policy != null) {
                    noticeMsg.setRetryInterval(batch.policy.getRetryInterval());
                    noticeMsg.setRetryPolicy(batch.policy.getRetryPolicy());
                    if (batch.policy.getRetryEnabled()) {
                        noticeMsg.setMaxRetries(batch.policy.getMaxRetries());
                    }
                }
            }

            if (system) {
                saveBatch(batch);
                List<Integer> idList = Collections.copyToList(batch.recipientRecords.values(), SysNoticeMsg::getUserId);
                try {
                    batch.sender.send(NoticeSendBo.fromNotice(notice, batch.config, null, idList));
                } catch (RuntimeException exception) {
                    log.warn("Notice push failed: tenantId={}, typeId={}", tenantId, noticeType.getTypeId(), exception);
                }
            } else {
                // 每个目标独立发送和计数，失败不阻止其他接收者和渠道
                for (SysNoticeMsg noticeMsg : batch.recipientRecords.values()) {
                    if (noticeMsg.getStatus() != NoticeSendStatus.FAILURE) {
                        try {
                            NoticeSendBo sendBo = NoticeSendBo.fromMessage(notice, noticeMsg, batch.config);
                            sendBo.setAuthProvider(batch.authProvider);
                            batch.sender.send(sendBo);
                            noticeMsg.setStatus(NoticeSendStatus.SUCCESS);
                        } catch (RuntimeException exception) {
                            failMessage(noticeMsg, exception);
                        }
                    }
                    // 联系方式或绑定缺失场景，保留重试机会，补齐资料后可重新发送
                    if (noticeMsg.getStatus() == NoticeSendStatus.FAILURE && retryEnabled) {
                        noticeMsg.setRetryStatus(NoticeRetryStatus.PENDING);
                        noticeMsg.setNextRetryTime(new Date(now.getTime() + batch.policy.getRetryInterval() * 1000L));
                    }
                }
                // 保存消息记录
                saveBatch(batch);
            }
            result.getResults().addAll(Collections.copyToList(batch.recipientRecords.values(),
                    noticeMsg -> NoticeDispatchResult.RecipientResult.fromMessage(notice.getChannelType(), noticeMsg)));
        }
        return result;
    }

    /**
     * 重试失败记录（保留内容和接收目标，重新读取发送配置）
     *
     * @param tenantId 租户id
     * @param id 消息记录id
     */
    public NoticeDispatchResult.RecipientResult retry(Integer tenantId, Long id) {
        // 仅处理仍有效的失败记录；已撤销内容或已停用类型、渠道不再发送。
        SysNoticeMsg message = noticeRepositoryFacade.queryMsgById(tenantId, id);
        if (message == null || message.getStatus() != NoticeSendStatus.FAILURE
                || message.getDeleteStatus() != 0) {
            return null;
        }
        SysNotice notice = noticeRepositoryFacade.queryById(tenantId, null, message.getNoticeId(), null, null);
        if (notice == null || notice.getChannelType() == NoticeChannelType.SYSTEM
                || notice.getNoticeStatus() != NoticeStatus.PUBLISHED) {
            return null;
        }
        SysNoticeType type = typeRepositoryFacade.queryById(tenantId, notice.getTypeId());
        if (type == null || type.getIsDeleted() != 0 || type.getStatus() != EnableStatus.ENABLE) {
            return null;
        }
        SysNoticeChannel channel = channelRepositoryFacade.queryByType(tenantId, notice.getTypeId(), notice.getChannelType());
        if (channel == null || channel.getStatus() != EnableStatus.ENABLE) {
            return null;
        }

        // 个人目标重试仍须是有效账号及本租户成员，避免继续向已离开或停用的人员发送。
        SysUser recipientUser = null;
        boolean invalidUser = false;
        if (message.getUserId() != null && !channel.isGroup()) {
            List<SysUser> users = userRepositoryFacade.queryAccountContactsByIds(
                    tenantId == 1 ? null : tenantId, List.of(message.getUserId()));
            invalidUser = users.isEmpty();
            if (!invalidUser) {
                recipientUser = users.get(0);
            }
        }

        // 保留内容快照；企业渠道按最新模式读取群配置或重新解析所选用户绑定。
        SysAuthProvider authProvider = null;
        if (notice.getChannelType() == NoticeChannelType.DINGTALK || notice.getChannelType() == NoticeChannelType.WECHAT) {
            Map<String, Object> config = channel.getConfigJson() == null ? Map.of() : channel.getConfigJson();
            if (channel.isGroup()) {
                message.setRecipientType(NoticeRecipientType.WEBHOOK);
                message.setRecipient((String) config.get("webhook"));
            } else {
                ProviderCode providerCode = notice.getChannelType() == NoticeChannelType.DINGTALK ? ProviderCode.DINGTALK : ProviderCode.WECHAT;
                authProvider = authRepositoryFacade.queryOauthProviderByCode(providerCode);
                HttpAsserts.isTrue(authProvider != null && authProvider.getStatus() == EnableStatus.ENABLE,
                        BAD_REQUEST, "{admin.auth.provider.unavailable}");
                Map<Integer, String> members = recipientUser == null ? Map.of()
                        : queryMemberIds(authProvider, List.of(message.getUserId()));
                message.setRecipientType(NoticeRecipientType.USER);
                message.setRecipient(message.getUserId() == null ? null : members.get(message.getUserId()));
            }
        }
        // 用户的邮箱、手机号可能已补齐或修改，重试时重新解析
        if (message.getUserId() != null && (notice.getChannelType() == NoticeChannelType.EMAIL
                || notice.getChannelType() == NoticeChannelType.SMS)) {
            String address = null;
            if (recipientUser != null) {
                address = notice.getChannelType() == NoticeChannelType.EMAIL
                        ? recipientUser.getUserEmail() : recipientUser.getUserPhone();
            }
            message.setRecipient(StringUtils.trimToNull(address));
        }
        SysNoticeTypeChannel policy = channelRepositoryFacade.queryPolicy(tenantId, notice.getTypeId(), notice.getChannelType());
        NoticeChannelSender sender = channelSenders.stream().filter(item -> item.channelType() == notice.getChannelType())
                .findFirst().orElseThrow();

        // 先独立提交重试抢占，避免多个执行入口重复发送同一条消息。
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);
        transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        boolean started = transaction.execute(status -> noticeBiz.beginRetry(message, policy, new Date()));
        if (!started) {
            return null;
        }

        // 使用最新发送配置尝试投递，缺少企业绑定时直接记录失败原因。
        message.setErrorCode(null);
        message.setErrorMessage(null);
        try {
            if (invalidUser) {
                message.setErrorCode("user.invalid");
                message.setErrorMessage(I18Messages.msg("admin.notice.recipient.user.invalid"));
            } else if (StringUtils.isBlank(message.getRecipient())) {
                String key = switch (notice.getChannelType()) {
                    case EMAIL -> "admin.notice.recipient.email.missing";
                    case SMS -> "admin.notice.recipient.phone.missing";
                    case DINGTALK -> "admin.notice.recipient.dingtalk.unbound";
                    case WECHAT -> "admin.notice.recipient.wechat.unbound";
                    case SYSTEM -> "admin.notice.recipient.invalid";
                };
                if (message.getRecipientType() == NoticeRecipientType.WEBHOOK) {
                    key = "admin.notice.recipient.invalid";
                }
                message.setErrorCode(key.substring("admin.notice.recipient.".length()));
                message.setErrorMessage(I18Messages.msg(key));
            } else {
                NoticeSendBo sendBo = NoticeSendBo.fromMessage(notice, message, channel.getConfigJson());
                sendBo.setAuthProvider(authProvider);
                sender.send(sendBo);
                message.setStatus(NoticeSendStatus.SUCCESS);
            }
        } catch (RuntimeException exception) {
            failMessage(message, exception);
        }

        // 保存本次结果，并根据剩余次数决定结束重试或安排下次执行。
        transaction.executeWithoutResult(status -> noticeBiz.completeRetry(message, new Date()));
        return NoticeDispatchResult.RecipientResult.fromMessage(notice.getChannelType(), message);
    }

    /**
     * 保存催办消息
     */
    public void saveFlowReminder(String eventId, Integer tenantId, Integer userId, String userName, String title,
                                 Integer senderId, String senderName, String operator, Date time) {
        SysNotice notice = new SysNotice();
        notice.setTenantId(tenantId);
        notice.setChannelType(NoticeChannelType.SYSTEM);
        notice.setEventId(eventId);
        notice.setEventType(FlowNoticeEventType.FLOW_REMINDER);
        notice.setTitle(title);
        notice.setContent("<p>催办提醒: </p><p>" + HtmlUtils.htmlEscape(title) + "</p>");
        notice.setContentFormat(NoticeContentFormat.RICH_TEXT);
        notice.setNoticeStatus(NoticeStatus.PUBLISHED);
        notice.setCommentEnabled(EnableStatus.DISABLE);
        notice.setSenderId(senderId);
        notice.setSenderName(senderName);
        notice.setPublishTime(time);
        notice.setCreateBy(operator);
        notice.setUpdateBy(notice.getCreateBy());
        notice.setCreateTime(time);
        notice.setUpdateTime(time);
        SysNoticeMsg message = new SysNoticeMsg();
        message.setUserId(userId);
        message.setUserName(userName);
        message.setCreateTime(time);
        message.setUpdateTime(time);
        if (!noticeBiz.saveMessage(notice, List.of(message))) {
            return;
        }

        // 收件记录随催办事务提交，实时提醒失败不撤销已经保存的消息。
        NoticeChannelSender sender = channelSenders.stream().filter(
                item -> item.channelType() == NoticeChannelType.SYSTEM).findFirst().orElseThrow();
        NoticeSendBo sendBo = NoticeSendBo.fromNotice(notice, Map.of(), null, List.of(userId));
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    sender.send(sendBo);
                } catch (RuntimeException exception) {
                    log.warn("Flow notice push failed: tenantId={}, noticeId={}", tenantId, notice.getNoticeId(), exception);
                }
            }
        });
    }

    private SysNotice newNotice(Integer tenantId, Long typeId, SysNoticeTemplate template, RenderedContent content) {
        SysNotice notice = new SysNotice();
        notice.setTenantId(tenantId);
        notice.setTypeId(typeId);
        notice.setChannelType(template.getChannelType());
        notice.setTemplateId(template.getTemplateId());
        notice.setTitle(content.title());
        notice.setContent(content.body());
        notice.setButtonText(content.buttonText());
        notice.setButtonUrl(content.buttonUrl());
        notice.setContentFormat(template.getContentFormat());
        notice.setNoticeStatus(NoticeStatus.PUBLISHED);
        notice.setCommentEnabled(EnableStatus.DISABLE);
        notice.setSenderName("system");
        notice.setCreateBy("system");
        notice.setUpdateBy("system");
        return notice;
    }

    private Map<Integer, String> queryMemberIds(SysAuthProvider provider, List<Integer> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        String corpId = provider.getClientId();
        if (provider.getProviderCode() == ProviderCode.DINGTALK) {
            corpId = provider.getCorpId();
        }
        HttpAsserts.notBlank(corpId, BAD_REQUEST, "{admin.notice.channel.config.invalid}");
        Map<Integer, String> members = new LinkedHashMap<>();
        for (SysAuthIdentity identity : authRepositoryFacade.queryProviderIdentities(provider.getProviderId(), userIds)) {
            if (Objects.equals(corpId, identity.getCorpId()) && StringUtils.isNotBlank(identity.getMemberId())) {
                members.put(identity.getUserId(), identity.getMemberId());
            }
        }
        return members;
    }

    // 推送失败不影响消息记录
    private void saveBatch(SameContentBatch batch) {
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);
        transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transaction.executeWithoutResult(
                status -> noticeBiz.saveMessage(batch.notice, new ArrayList<>(batch.recipientRecords.values())));
    }

    private void failMessage(SysNoticeMsg noticeMsg, RuntimeException exception) {
        noticeMsg.setStatus(NoticeSendStatus.FAILURE);
        noticeMsg.setErrorCode(exception.getClass().getSimpleName());
        noticeMsg.setErrorMessage(I18Messages.msg("admin.notice.send.failed"));
    }

    private String render(String text, Map<String, ?> variables) {
        Matcher matcher = VARIABLE.matcher(text);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            Object value = variables == null ? null : variables.get(matcher.group(1));
            HttpAsserts.notNull(value, BAD_REQUEST, "{admin.notice.template.variable.null}", matcher.group(1));
            matcher.appendReplacement(result, Matcher.quoteReplacement(String.valueOf(value)));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * 消息发送前生成的内容快照
     *
     * @param title 渲染后的标题
     * @param body 渲染后的正文
     * @param contentParams 实际发送的参数
     * @param buttonText 卡片按钮文字
     * @param buttonUrl 卡片跳转地址
     * @author shanhuiming
     */
    private record RenderedContent(String title, String body,
                                   Map<String, Object> contentParams, String buttonText, String buttonUrl) {

    }

    /**
     * 同一渠道下，发送内容相同的一批接收目标及其发送配置
     */
    @RequiredArgsConstructor
    private static class SameContentBatch {
        private final SysNotice notice;
        private final NoticeChannelSender sender;
        private final SysNoticeTypeChannel policy;
        private final Map<String, Object> config;
        private final SysAuthProvider authProvider;
        private final Map<String, SysNoticeMsg> recipientRecords = new LinkedHashMap<>();
    }
}
