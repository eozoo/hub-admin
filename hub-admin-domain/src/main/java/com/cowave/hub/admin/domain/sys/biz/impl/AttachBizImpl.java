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
package com.cowave.hub.admin.domain.sys.biz.impl;

import com.cowave.hub.admin.domain.sys.enums.AttachType;
import com.cowave.hub.admin.domain.sys.biz.AttachBiz;
import com.cowave.hub.admin.domain.sys.entity.SysAttach;
import com.cowave.hub.admin.domain.sys.entity.SysAttachOwner;
import com.cowave.hub.admin.domain.sys.entity.dto.AttachDto;
import com.cowave.hub.admin.domain.sys.repository.AttachRepository;
import com.cowave.hub.admin.domain.sys.store.AttachStore;
import com.cowave.zoo.http.client.asserts.HttpAsserts;
import com.cowave.zoo.tools.Converts;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.DigestUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.Objects;

import static com.cowave.zoo.http.client.constants.HttpCode.BAD_REQUEST;
import static com.cowave.zoo.http.client.constants.HttpCode.FORBIDDEN;

/**
 * @author shanhuiming
 */
@RequiredArgsConstructor
@Component
public class AttachBizImpl implements AttachBiz {
    private final AttachRepository attachRepository;
    private final AttachStore attachStore;

    @Override
    public void image(HttpServletResponse response, SysAttach attach) throws Exception {
        attachStore.image(response, attach);
    }

    @Override
    public void upload(MultipartFile file, SysAttach attach, SysAttachOwner owner) throws Exception {
        HttpAsserts.isFalse(file.isEmpty(), BAD_REQUEST, "{admin.attach.empty}");
        // 图片校验
        boolean image = owner.getAttachType() == AttachType.LOGO || owner.getAttachType() == AttachType.AVATAR
                || owner.getAttachType() == AttachType.IMAGE;
        if (image) {
            HttpAsserts.isTrue(file.getSize() <= 5 * 1024 * 1024, BAD_REQUEST, "{admin.attach.image.size}");
            boolean imageValid;
            try (InputStream stream = file.getInputStream()) {
                imageValid = ImageIO.read(stream) != null;
            } catch (IOException exception) {
                imageValid = false;
            }
            HttpAsserts.isTrue(imageValid, BAD_REQUEST, "{admin.attach.image.invalid}");
        }
        // 附件md5
        String md5;
        try (InputStream stream = file.getInputStream()) {
            md5 = DigestUtils.md5DigestAsHex(stream);
        }
        attach.setMd5(md5);
        // 文件已经上传过则直接复用信息
        SysAttach preAttach = attachRepository.queryByMd5(attach.getTenantId(), md5);
        if (preAttach == null) {
            attachRepository.save(attach);
        } else {
            Converts.copyProperties(preAttach, attach);
        }
        // 保存附件关联
        owner.setAttachId(attach.getAttachId());
        owner.setAccessKey(UUID.randomUUID().toString());
        attachRepository.saveOwner(owner);
        // 实际上传文件
        if (preAttach == null) {
            attachStore.upload(file, attach);
        }
    }

    @Override
    public void download(HttpServletResponse response, SysAttach attach) throws Exception {
        attachStore.download(response, attach);
    }

    @Override
    public String preview(SysAttach attach) throws Exception {
        return attachStore.preview(attach);
    }

    @Override
    public void delete(Integer tenantId, List<Long> ids, String operator, Date updateTime) {
        attachRepository.deleteAttachments(tenantId, ids, operator, updateTime);
    }

    @Override
    public void bindOwner(Long id, String ownerId, String ownerModule, AttachType attachType, String operator, Date updateTime) {
        // 校验上传时保存的附件关联数据
        SysAttachOwner owner = attachRepository.queryOwner(id);
        HttpAsserts.notNull(owner, BAD_REQUEST, "{admin.attach.owner.invalid}");
        HttpAsserts.equals(ownerModule, owner.getOwnerModule(), BAD_REQUEST, "{admin.attach.owner.invalid}");
        HttpAsserts.equals(attachType, owner.getAttachType(), BAD_REQUEST, "{admin.attach.owner.invalid}");
        // ownerId == null只有上传人可以绑定，已经绑定则只能继续绑定到原宿主
        boolean owned = owner.getOwnerId() == null
                ? Objects.equals(operator, owner.getCreateBy()) : ownerId.equals(owner.getOwnerId());
        HttpAsserts.isTrue(owned, FORBIDDEN, "{admin.attach.owner.invalid}");
        owner.setOwnerId(ownerId);
        owner.setUpdateBy(operator);
        owner.setUpdateTime(updateTime);
        boolean updated = attachRepository.updateOwner(owner);
        HttpAsserts.isTrue(updated, FORBIDDEN, "{admin.attach.owner.invalid}");
    }

    @Override
    public void removeOwners(Integer tenantId, String ownerId, String ownerModule, List<Long> ids) {
        List<AttachDto> attachments = attachRepository.queryByIds(tenantId, ids);
        List<Long> attachIds = attachments.stream().filter(
                attach -> Objects.equals(ownerId, attach.getOwnerId())
                        && Objects.equals(ownerModule, attach.getOwnerModule()))
                .map(AttachDto::getAttachId).distinct().toList();
        attachRepository.removeOwners(tenantId, ownerId, ownerModule, ids);
        // 清理没有引用的附件
        List<SysAttach> removed = attachRepository.removeUnreferenced(attachIds);
        for (SysAttach attach : removed) {
            attachStore.delete(attach);
        }
    }

    @Override
    public void clearByOwner(String ownerId, String ownerModule, AttachType attachType, Long id, String operator, Date updateTime) {
        attachRepository.clearByOwner(ownerId, ownerModule, attachType, id, operator, updateTime);
    }

    @Override
    public String previewLatestByOwner(String ownerId, String ownerModule, AttachType attachType) throws Exception {
        AttachDto attach = attachRepository.queryLatestByOwner(ownerId, ownerModule, attachType);
        return attach == null ? null : attachStore.preview(attach);
    }

    @Override
    public void reserveByOwner(String ownerId, String ownerModule, AttachType attachType, int reserve, String operator, Date updateTime) {
        List<Long> ids = attachRepository.queryOwnerIds(ownerId, ownerModule, attachType);
        List<Long> expiredIds = ids.stream().skip(Math.max(reserve, 0)).toList();
        attachRepository.deleteOwners(ownerId, ownerModule, attachType, expiredIds, operator, updateTime);
    }
}
