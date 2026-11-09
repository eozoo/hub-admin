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
package com.cowave.hub.admin.service.sys.impl;

import com.cowave.hub.admin.domain.rbac.biz.UserBiz;
import com.cowave.hub.admin.domain.notice.repository.facade.NoticeRepositoryFacade;
import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import com.cowave.hub.admin.domain.notice.enums.NoticeChannelType;
import com.cowave.hub.admin.domain.rbac.entity.SysUser;
import com.cowave.hub.admin.domain.sys.enums.OpModule;
import com.cowave.hub.admin.domain.sys.enums.AttachType;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.biz.AttachBiz;
import com.cowave.hub.admin.domain.sys.entity.SysAttach;
import com.cowave.hub.admin.domain.sys.entity.SysAttachOwner;
import com.cowave.hub.admin.domain.sys.entity.command.AttachUpload;
import com.cowave.hub.admin.domain.sys.entity.query.AttachQuery;
import com.cowave.hub.admin.domain.sys.entity.dto.AttachDto;
import com.cowave.hub.admin.domain.sys.entity.vo.AttachVo;
import com.cowave.hub.admin.domain.sys.repository.facade.AttachRepositoryFacade;
import com.cowave.hub.admin.domain.sys.repository.facade.IssueRepositoryFacade;
import com.cowave.hub.admin.domain.sys.entity.SysIssueComment;
import com.cowave.hub.admin.domain.sys.enums.IssueCommentType;
import com.cowave.hub.admin.service.sys.AttachService;
import com.cowave.zoo.framework.access.Access;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.tools.DateUtils;
import jakarta.servlet.http.HttpServletResponse;
import com.cowave.zoo.tools.Collections;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;
import static com.cowave.zoo.http.client.constants.HttpCode.FORBIDDEN;
import static com.cowave.zoo.http.client.constants.HttpCode.NOT_FOUND;

/**
 * @author shanhuiming
 */
@Service
@RequiredArgsConstructor
public class AttachServiceImpl implements AttachService {
    private final AttachBiz attachBiz;
    private final UserBiz userBiz;
    private final AttachRepositoryFacade attachRepositoryFacade;
    private final IssueRepositoryFacade issueRepositoryFacade;
    private final NoticeRepositoryFacade noticeRepositoryFacade;

    @Override
    public void image(HttpServletResponse response, String md5) throws Exception {
        SysAttach attach = attachRepositoryFacade.queryPublicImageByMd5(md5);
        HttpAsserts.notNull(attach, NOT_FOUND, "{admin.attach.not.exist}");
        attachBiz.image(response, attach);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public AttachVo upload(MultipartFile file, AttachUpload upload) throws Exception {
        // 文件名称&后缀
        String fileName = org.springframework.util.StringUtils.getFilename(file.getOriginalFilename());
        HttpAsserts.notBlank(fileName, BAD_REQUEST, "{admin.attach.name.invalid}");
        String extension = org.springframework.util.StringUtils.getFilenameExtension(fileName);
        // 文件宿主
        SysAttachOwner owner = upload.newOwner();
        if (OpModule.SYSTEM_NOTICE.equals(owner.getOwnerModule())
                || OpModule.SYSTEM_ISSUE.equals(owner.getOwnerModule())
                || OpModule.SYSTEM_ISSUE_COMMENT.equals(owner.getOwnerModule())) {
            // 正文媒体由保存宿主时绑定，上传阶段不能指定宿主或开放匿名访问。
            HttpAsserts.isNull(owner.getOwnerId(), BAD_REQUEST, "{admin.attach.owner.invalid}");
            owner.setIsPrivate(1);
        }
        if (OpModule.SYSTEM_TENANT.equals(owner.getOwnerModule()) && owner.getAttachType() == AttachType.LOGO) {
            HttpAsserts.isNull(owner.getOwnerId(), BAD_REQUEST, "{admin.tenant.logo.invalid}");
        }
        if (OpModule.SYSTEM_USER.equals(owner.getOwnerModule()) && owner.getAttachType() == AttachType.AVATAR) {
            HttpAsserts.equals(Access.userAccount(), owner.getOwnerId(), FORBIDDEN, "{admin.attach.owner.invalid}");
        }
        owner.setTenantId(Access.tenantId());
        owner.setAttachName(fileName);
        // 文件记录
        SysAttach attach = new SysAttach();
        attach.setTenantId(Access.tenantId());
        attach.setAttachName(fileName);
        attach.setFileType(extension);
        attach.setContentType(StringUtils.defaultIfBlank(file.getContentType(), "application/octet-stream"));
        attach.setAttachSize(file.getSize());
        attach.setAttachPath(DateUtils.format("yyyy-MM") + "/" + UUID.randomUUID()
                + (StringUtils.isBlank(extension) ? "" : "." + extension));
        attach.setStorageType("minio");
        attach.setBucketName(Access.tenantCode());
        attachBiz.upload(file, attach, owner);
        // 用户头像需要回填下
        if (OpModule.SYSTEM_USER.equals(owner.getOwnerModule()) && owner.getAttachType() == AttachType.AVATAR) {
            SysUser user = new SysUser();
            user.setUserId(Access.userId());
            user.setUserAvatar("/api/v1/attach/url/" + owner.getAccessKey());
            user.setUpdateBy(Access.userAccount());
            user.setUpdateTime(Access.accessTime());
            userBiz.updateAccountAvatar(user);
        }
        // 预览地址
        AttachVo vo = AttachVo.fromAttach(attach, owner);
        vo.setViewUrl(attachBiz.preview(attach));
        return vo;
    }

    @Override
    public void download(HttpServletResponse response, Long id) throws Exception {
        AttachDto attach = queryAccessibleAttachment(attachRepositoryFacade.queryOwner(id));
        HttpAsserts.notNull(attach, NOT_FOUND, "{admin.attach.not.exist}");
        attachBiz.download(response, attach);
    }

    @Override
    public String preview(Long id) throws Exception {
        AttachDto attach = queryAccessibleAttachment(attachRepositoryFacade.queryOwner(id));
        return attach == null ? null : attachBiz.preview(attach);
    }

    @Override
    public Page<AttachVo> list(AttachQuery query, long pageIndex, long pageSize) {
        Page<AttachDto> attachments = attachRepositoryFacade.queryList(Access.tenantId(), query, pageIndex, pageSize);
        Page<AttachVo> page = new Page<>(attachments.getCurrent(), attachments.getSize(), attachments.getTotal());
        page.setRecords(Collections.copyToList(attachments.getRecords(), AttachVo::fromAttach));
        return page;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Long> ids) {
        attachBiz.delete(Access.tenantId(), ids, Access.userAccount(), Access.accessTime());
    }

    @Override
    public String url(String accessKey) throws Exception {
        AttachDto attach = queryAccessibleAttachment(attachRepositoryFacade.queryOwnerByAccessKey(accessKey));
        return attach == null ? null : attachBiz.preview(attach);
    }

    private AttachDto queryAccessibleAttachment(SysAttachOwner owner) {
        if (owner == null) {
            return null;
        }
        boolean noticeMedia = OpModule.SYSTEM_NOTICE.equals(owner.getOwnerModule());
        boolean issueMedia = OpModule.SYSTEM_ISSUE.equals(owner.getOwnerModule());
        boolean commentMedia = OpModule.SYSTEM_ISSUE_COMMENT.equals(owner.getOwnerModule());
        // 临时正文附件只允许上传者预览
        if ((noticeMedia || issueMedia || commentMedia) && owner.getOwnerId() == null) {
            if (!Objects.equals(owner.getCreateBy(), Access.userAccount())) {
                return null;
            }
        } else if (noticeMedia) {
            // notice可见
            Long noticeId = Long.valueOf(owner.getOwnerId());
            boolean visible = noticeRepositoryFacade.queryVisible(Access.tenantId(), Access.userId(),
                    Access.isAdminUser(), noticeId, SysNoticeType.CUSTOM_TYPE, NoticeChannelType.SYSTEM);
            if (!visible) {
                return null;
            }
        } else if (issueMedia || commentMedia) {
            // issue属于全局内容， 但是评论附件要求评论未删除且为普通评论
            Long issueId = Long.valueOf(owner.getOwnerId());
            if (commentMedia) {
                SysIssueComment comment = issueRepositoryFacade.queryCommentById(issueId);
                if (comment == null || comment.getCommentType() != IssueCommentType.COMMENT) {
                    return null;
                }
                issueId = comment.getIssueId();
            }
            if (issueRepositoryFacade.queryById(issueId) == null) {
                return null;
            }
        } else {
            // 头像、租户Logo跨租户展示，其他附件仅限关联租户。
            boolean avatar = OpModule.SYSTEM_USER.equals(owner.getOwnerModule()) && owner.getAttachType() == AttachType.AVATAR;
            boolean tenantLogo = OpModule.SYSTEM_TENANT.equals(owner.getOwnerModule()) && owner.getAttachType() == AttachType.LOGO;
            if (!avatar && !tenantLogo && !Objects.equals(Access.tenantId(), owner.getTenantId())) {
                return null;
            }
        }
        // 权限通过后，再按关联的来源租户读取文件
        return attachRepositoryFacade.queryById(owner.getTenantId(), owner.getId());
    }
}
