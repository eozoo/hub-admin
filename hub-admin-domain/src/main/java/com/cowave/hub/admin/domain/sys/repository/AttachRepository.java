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
package com.cowave.hub.admin.domain.sys.repository;

import com.cowave.hub.admin.domain.sys.enums.AttachType;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cowave.hub.admin.domain.sys.entity.SysAttach;
import com.cowave.hub.admin.domain.sys.entity.SysAttachOwner;
import com.cowave.hub.admin.domain.sys.repository.facade.AttachRepositoryFacade;

import java.util.Date;
import java.util.List;

/**
 * @author shanhuiming
 */
public interface AttachRepository extends AttachRepositoryFacade, IService<SysAttach> {

    /**
     * 逻辑删附件关联
     */
    void deleteAttachments(Integer tenantId, List<Long> ids, String operator, Date updateTime);

    /**
     * 保存附件关联
     */
    void saveOwner(SysAttachOwner owner);

    /**
     * 更新附件关联
     */
    boolean updateOwner(SysAttachOwner owner);

    /**
     * 物理删除指定宿主附件关联
     */
    void removeOwners(Integer tenantId, String ownerId, String ownerModule, List<Long> ids);

    /**
     * 删除无引用附件
     */
    List<SysAttach> removeUnreferenced(List<Long> attachIds);

    /**
     * 清理宿主附件关联，保留id指定的关联
     */
    void clearByOwner(String ownerId, String ownerModule, AttachType attachType, Long id, String operator, Date updateTime);

    /**
     * 逻辑删除指定宿主附件关联
     */
    void deleteOwners(String ownerId, String ownerModule, AttachType attachType, List<Long> ids, String operator, Date updateTime);
}
