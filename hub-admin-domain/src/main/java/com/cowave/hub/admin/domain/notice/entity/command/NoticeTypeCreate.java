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
package com.cowave.hub.admin.domain.notice.entity.command;

import com.cowave.hub.admin.domain.notice.entity.SysNoticeType;
import com.cowave.hub.admin.domain.rbac.enums.EnableStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shanhuiming
 */
@Getter
@Setter
public class NoticeTypeCreate {

    /**
     * 类型编码
     */
    @NotBlank(message = "{admin.notice.type.code.null}")
    private String typeCode;

    /**
     * 类型名称
     */
    @NotBlank(message = "{admin.notice.type.name.null}")
    private String typeName;

    /**
     * 启用状态
     */
    @NotNull(message = "{admin.notice.status.null}")
    private EnableStatus status;

    public SysNoticeType newType() {
        SysNoticeType type = new SysNoticeType();
        type.setTypeCode(typeCode.trim());
        type.setTypeName(typeName.trim());
        type.setStatus(status);
        return type;
    }
}
