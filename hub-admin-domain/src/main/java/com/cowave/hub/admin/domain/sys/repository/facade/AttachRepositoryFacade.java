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
package com.cowave.hub.admin.domain.sys.repository.facade;

import com.cowave.hub.admin.domain.sys.enums.AttachType;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cowave.hub.admin.domain.sys.entity.SysAttach;
import com.cowave.hub.admin.domain.sys.entity.SysAttachOwner;
import com.cowave.hub.admin.domain.sys.entity.dto.AttachDto;
import com.cowave.hub.admin.domain.sys.entity.query.AttachQuery;

import java.util.List;

/**
 * @author shanhuiming
 */
public interface AttachRepositoryFacade {

    /**
     * MD5匿名访问图片
     */
    SysAttach queryPublicImageByMd5(String md5);

    /**
     * ID查询
     */
    AttachDto queryById(Integer tenantId, Long id);

    /**
     * ID批量查询
     */
    List<AttachDto> queryByIds(Integer tenantId, List<Long> ids);

    /**
     * 列表
     */
    Page<AttachDto> queryList(Integer tenantId, AttachQuery query, long pageIndex, long pageSize);

    /**
     * 宿主附件列表
     */
    List<AttachDto> queryByOwner(String ownerId, String ownerModule, AttachType attachType);

    /**
     * 批量查询宿主附件
     */
    List<AttachDto> queryByOwners(List<String> ownerIds, String ownerModule, AttachType attachType);

    /**
     * 查询宿主最新附件
     */
    AttachDto queryLatestByOwner(String ownerId, String ownerModule, AttachType attachType);

    /**
     * 按MD5查询附件
     */
    SysAttach queryByMd5(Integer tenantId, String md5);

    /**
     * 查询附件关联
     */
    SysAttachOwner queryOwner(Long id);

    /**
     * 按创建时间倒序查询宿主附件关联ID
     */
    List<Long> queryOwnerIds(String ownerId, String ownerModule, AttachType attachType);

    /**
     * 按访问标识查询附件关联
     */
    SysAttachOwner queryOwnerByAccessKey(String accessKey);

}
