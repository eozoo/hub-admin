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
package com.cowave.hub.admin.domain.sys.entity.command;

import com.cowave.hub.admin.domain.sys.enums.AttachType;
import com.cowave.hub.admin.domain.sys.entity.SysAttachOwner;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class AttachUpload {

    /**
     * 宿主ID
     */
    @Size(max = 64)
    private String ownerId;

    /**
     * 宿主模块
     */
    @NotBlank(message = "{admin.attach.module.null}")
    @Size(max = 100)
    private String ownerModule;

    /**
     * 附件类型
     */
    @NotNull(message = "{admin.attach.type.null}")
    private AttachType attachType;

    /**
     * 是否私有，0 否，1 是
     */
    @NotNull(message = "{admin.attach.private.null}")
    @Min(0)
    @Max(1)
    private Integer isPrivate = 1;

    /**
     * 转换附件关联信息
     */
    public SysAttachOwner newOwner() {
        SysAttachOwner attach = new SysAttachOwner();
        attach.setOwnerId(StringUtils.isBlank(ownerId) ? null : ownerId);
        attach.setOwnerModule(ownerModule);
        attach.setAttachType(attachType);
        attach.setIsPrivate(isPrivate);
        return attach;
    }
}
