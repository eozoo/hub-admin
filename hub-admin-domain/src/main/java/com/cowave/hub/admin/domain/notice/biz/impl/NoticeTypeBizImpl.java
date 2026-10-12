package com.cowave.hub.admin.domain.notice.biz.impl;

import com.cowave.hub.admin.domain.notice.biz.NoticeTypeBiz;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeTypeChannel;
import com.cowave.hub.admin.domain.notice.enums.NoticeRecordMode;
import com.cowave.hub.admin.domain.notice.repository.NoticeTypeRepository;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Component
@RequiredArgsConstructor
public class NoticeTypeBizImpl implements NoticeTypeBiz {
    private final NoticeTypeRepository typeRepository;

    @Override
    public void create(SysNoticeType type) {
        HttpAsserts.isFalse(typeRepository.codeConflict(type.getTenantId(), type.getTypeCode(), null),
                BAD_REQUEST, "{admin.notice.type.code.conflict}");
        typeRepository.save(type);
    }

    @Override
    public void update(SysNoticeType type) {
        SysNoticeType preType = typeRepository.queryById(type.getTenantId(), type.getTypeId());
        if (preType == null || preType.getIsDeleted() == 1) {
            return;
        }
        // 内置类型编码固定
        if (preType.isBuiltin()) {
            HttpAsserts.equals(preType.getTypeCode(), type.getTypeCode(),
                    BAD_REQUEST, "{admin.notice.type.builtin}");
        }
        HttpAsserts.isFalse(typeRepository.codeConflict(type.getTenantId(), type.getTypeCode(), type.getTypeId()),
                BAD_REQUEST, "{admin.notice.type.code.conflict}");
        typeRepository.updateType(type);
    }

    @Override
    public void delete(Integer tenantId, Long id) {
        SysNoticeType preType = typeRepository.queryById(tenantId, id);
        if (preType == null || preType.getIsDeleted() == 1) {
            return;
        }
        HttpAsserts.isFalse(preType.isBuiltin(), BAD_REQUEST, "{admin.notice.type.builtin}");
        typeRepository.deleteType(tenantId, id);
    }

    @Override
    public void updatePolicy(SysNoticeTypeChannel channel) {
        // 重试依赖失败记录，选择不记录时不能启用重试
        HttpAsserts.isTrue(!channel.getRetryEnabled() || channel.getRecordMode() != NoticeRecordMode.NONE,
                BAD_REQUEST, "{admin.notice.retry.record.required}");
        Integer tenantId = channel.getTenantId();
        Long typeId = channel.getTypeId();
        SysNoticeType noticeType = typeRepository.queryById(tenantId, typeId);
        HttpAsserts.isTrue(noticeType != null && noticeType.getIsDeleted() == 0,
                BAD_REQUEST, "{admin.notice.type.not.exist}");
        if (noticeType.isRegisterCaptcha()) {
            // 验证码由注册流程同步发送，不可以重试
            HttpAsserts.isFalse(channel.getRetryEnabled(),
                    BAD_REQUEST, "{admin.notice.captcha.retry.unsupported}");
        }
        // 保存或更新
        SysNoticeTypeChannel preChannel = typeRepository.queryPolicy(tenantId, typeId, channel.getChannelType());
        if (preChannel == null) {
            typeRepository.createPolicy(channel);
        } else {
            typeRepository.updatePolicy(channel);
        }
    }
}
