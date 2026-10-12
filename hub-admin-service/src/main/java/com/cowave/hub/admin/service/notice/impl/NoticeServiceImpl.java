package com.cowave.hub.admin.service.notice.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.notice.biz.NoticeBiz;
import com.cowave.hub.admin.domain.notice.entity.SysNotice;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeMsg;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import com.cowave.hub.admin.domain.notice.entity.bo.NoticeSendBo;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeCommentSwitch;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeCreate;
import com.cowave.hub.admin.domain.notice.entity.command.NoticeUpdate;
import com.cowave.hub.admin.domain.notice.entity.query.NoticeQuery;
import com.cowave.hub.admin.domain.notice.entity.vo.NoticeVo;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.notice.repository.facade.NoticeRepositoryFacade;
import com.cowave.hub.admin.domain.notice.sender.NoticeChannelSender;
import com.cowave.hub.admin.domain.rbac2.entity.pto.UserNamePto;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysDeptRepositoryFacade;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysRoleRepositoryFacade;
import com.cowave.hub.admin.domain.rbac2.repository.facade.SysUserRepositoryFacade;
import com.cowave.hub.admin.domain.sys.enums.OpModule;
import com.cowave.hub.admin.domain.sys.biz.SysAttachBiz;
import com.cowave.hub.admin.domain.sys.entity.pto.AttachPto;
import com.cowave.hub.admin.domain.sys.repository.facade.SysAttachRepositoryFacade;
import com.cowave.hub.admin.service.notice.NoticeService;
import com.cowave.hub.admin.service.notice.support.HtmlContentSupport;
import com.cowave.hub.admin.domain.notice.enums.NoticeContentFormat;
import com.cowave.zoo.http.client.asserts.HttpHintException;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;

/**
 * @author shanhuiming
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NoticeServiceImpl implements NoticeService {
    private final SysAttachBiz attachBiz;
    private final HtmlContentSupport htmlContentSupport;
    private final SysAttachRepositoryFacade attachRepositoryFacade;
    private final NoticeBiz noticeBiz;
    private final NoticeRepositoryFacade noticeRepositoryFacade;
    private final SysUserRepositoryFacade userRepositoryFacade;
    private final SysDeptRepositoryFacade deptRepositoryFacade;
    private final SysRoleRepositoryFacade roleRepositoryFacade;
    private final List<NoticeChannelSender> channelSenders;

    @Override
    public Page<SysNotice> list(NoticeQuery query, long pageIndex, long pageSize) {
        return noticeRepositoryFacade.queryList(Access.tenantId(), Access.isAdminUser() ? null : Access.userId(), query,
                SysNoticeType.CUSTOM_TYPE, NoticeChannelType.SYSTEM, pageIndex, pageSize);
    }

    @Override
    public NoticeVo info(Long id) {
        SysNotice notice = noticeRepositoryFacade.queryById(Access.tenantId(),
                Access.isAdminUser() ? null : Access.userId(), id, SysNoticeType.CUSTOM_TYPE, NoticeChannelType.SYSTEM);
        if (notice != null) {
            List<AttachPto> attachments = attachRepositoryFacade.queryByOwner(
                    String.valueOf(id), OpModule.SYSTEM_NOTICE, null);
            NoticeVo vo = NoticeVo.fromNotice(notice, Collections.copyToList(attachments, AttachPto::getId));
            if (notice.getContentFormat() == NoticeContentFormat.RICH_TEXT
                    && notice.getContent() != null && notice.getContent().contains("data-owner-id")) {
                Map<String, String> keys = Collections.copyToMap(attachments,
                        attach -> String.valueOf(attach.getId()), AttachPto::getAccessKey);
                vo.setContent(htmlContentSupport.fillAccessKeys(notice.getContent(), keys));
            }
            vo.setUserOptions(userRepositoryFacade.queryUserOptions(notice.getTenantId(), notice.getTargetScope().getUserIds()));
            vo.setDeptOptions(deptRepositoryFacade.queryDeptOptions(notice.getTenantId(), notice.getTargetScope().getDeptIds()));
            vo.setRoleOptions(roleRepositoryFacade.queryRoleOptions(notice.getTenantId(), notice.getTargetScope().getRoleIds()));
            return vo;
        }
        return null;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long add(NoticeCreate noticeCreate) {
        SysNotice notice = noticeCreate.newNotice();
        notice.setContent(prepareContent(notice.getContent(), noticeCreate.getOwnerAttachIds()));
        notice.setTenantId(Access.tenantId());
        notice.setSenderId(Access.userId());
        notice.setSenderName(Access.userName());
        noticeBiz.add(notice);
        syncAttachments(notice, noticeCreate.getOwnerAttachIds());
        return notice.getNoticeId();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Long> ids) {
        for (Long id : ids) {
            SysNotice preNotice = noticeRepositoryFacade.queryById(Access.tenantId(), Access.isAdminUser() ? null : Access.userId(),
                    id, SysNoticeType.CUSTOM_TYPE, NoticeChannelType.SYSTEM);
            if (preNotice == null) {
                continue;
            }
            preNotice.setUpdateBy(Access.userAccount());
            preNotice.setUpdateTime(Access.accessTime());
            noticeBiz.delete(preNotice);
            // 删除草稿或已撤回的消息，清除附件关联
            if (preNotice.getIsDeleted() == 1) {
                attachBiz.clearByOwner(String.valueOf(id), OpModule.SYSTEM_NOTICE, null, null,
                        preNotice.getUpdateBy(), preNotice.getUpdateTime());
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(NoticeUpdate noticeUpdate) {
        SysNotice preNotice = noticeRepositoryFacade.queryById(Access.tenantId(), Access.isAdminUser() ? null : Access.userId(),
                noticeUpdate.getNoticeId(), SysNoticeType.CUSTOM_TYPE, NoticeChannelType.SYSTEM);
        if (preNotice == null) {
            return;
        }
        noticeUpdate.fillNotice(preNotice);
        preNotice.setContent(prepareContent(preNotice.getContent(), noticeUpdate.getOwnerAttachIds()));
        preNotice.setUpdateBy(Access.userAccount());
        preNotice.setUpdateTime(Access.accessTime());
        noticeBiz.edit(preNotice);
        syncAttachments(preNotice, noticeUpdate.getOwnerAttachIds());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void publish(Long id) {
        SysNotice preNotice = noticeRepositoryFacade.queryById(Access.tenantId(), Access.isAdminUser() ? null : Access.userId(),
                id, SysNoticeType.CUSTOM_TYPE, NoticeChannelType.SYSTEM);
        if (preNotice == null) {
            return;
        }
        List<UserNamePto> users = noticeBiz.publish(preNotice, Access.userAccount(), Access.accessTime());
        List<Integer> userIds = Collections.copyToList(users, UserNamePto::getUserId);
        if (!userIds.isEmpty()) {
            NoticeChannelSender sender = channelSenders.stream().filter(
                    channelSender -> channelSender.channelType() == NoticeChannelType.SYSTEM)
                    .findFirst().orElse(null);
            HttpAsserts.notNull(sender, BAD_REQUEST, "{admin.notice.channel.unsupported}");
            NoticeSendBo sendBo = new NoticeSendBo();
            sendBo.setTenantId(preNotice.getTenantId());
            sendBo.setUserIds(userIds);
            sendBo.setTitle(preNotice.getTitle());
            sendBo.setContent(preNotice.getContent());
            // 推送失败，不影响消息内容
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    try {
                        sender.send(sendBo);
                    } catch (Exception exception) {
                        log.warn("Message push failed, tenantId={}, noticeId={}", preNotice.getTenantId(), id, exception);
                    }
                }
            });
        }
    }

    @Override
    public Page<SysNoticeMsg> readers(Long noticeId, long pageIndex, long pageSize) {
        SysNotice notice = noticeRepositoryFacade.queryById(Access.tenantId(), Access.isAdminUser() ? null : Access.userId(),
                noticeId, SysNoticeType.CUSTOM_TYPE, NoticeChannelType.SYSTEM);
        if (notice == null) {
            return new Page<>(pageIndex, pageSize);
        }
        return noticeRepositoryFacade.queryReaders(Access.tenantId(), noticeId, pageIndex, pageSize);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateInteraction(NoticeCommentSwitch commentSwitch) {
        SysNotice preNotice = noticeRepositoryFacade.queryById(Access.tenantId(), Access.isAdminUser() ? null : Access.userId(),
                commentSwitch.getNoticeId(), SysNoticeType.CUSTOM_TYPE, NoticeChannelType.SYSTEM);
        if (preNotice == null) {
            return;
        }
        preNotice.setCommentEnabled(commentSwitch.getCommentEnabled());
        preNotice.setUpdateBy(Access.userAccount());
        preNotice.setUpdateTime(Access.accessTime());
        noticeBiz.updateInteraction(preNotice);
    }

    private void syncAttachments(SysNotice notice, Set<Long> ownerAttachIds) {
        String ownerId = String.valueOf(notice.getNoticeId());
        List<AttachPto> preAttachments = attachRepositoryFacade.queryByOwner(ownerId, OpModule.SYSTEM_NOTICE, null);
        // 确认附件属于当前租户，避免越权
        List<AttachPto> attachList = attachRepositoryFacade.queryByIds(notice.getTenantId(), List.copyOf(ownerAttachIds));
        HttpAsserts.equals(ownerAttachIds.size(), attachList.size(), BAD_REQUEST, "{admin.attach.owner.invalid}");
        // 附件绑定到消息
        for (AttachPto attach : attachList) {
            attachBiz.bindOwner(attach.getId(), ownerId,
                    OpModule.SYSTEM_NOTICE, attach.getAttachType(), notice.getUpdateBy(), notice.getUpdateTime());
        }
        // 清除本次未保留的附件
        List<Long> removedIds = Collections.filterCopyToList(preAttachments,
                AttachPto::getId, attach -> !ownerAttachIds.contains(attach.getId()));
        attachBiz.removeOwners(notice.getTenantId(), ownerId, OpModule.SYSTEM_NOTICE, removedIds);
    }

    private String prepareContent(String content, Set<Long> ownerAttachIds) {
        String html = htmlContentSupport.cleanRichText(content);
        Set<Long> mediaIds;
        try {
            mediaIds = htmlContentSupport.extractOwnerIds(html);
        } catch (IllegalArgumentException exception) {
            throw new HttpHintException(BAD_REQUEST, "{admin.attach.owner.invalid}");
        }
        // 正文中的媒体必须包含在本次保留的关联中，不能绕过附件绑定校验
        HttpAsserts.isTrue(ownerAttachIds.containsAll(mediaIds), BAD_REQUEST, "{admin.attach.owner.invalid}");
        // 草稿允许空内容，空标签不应被当作可发布正文
        return html == null || htmlContentSupport.hasContent(html) ? html : "";
    }

}
